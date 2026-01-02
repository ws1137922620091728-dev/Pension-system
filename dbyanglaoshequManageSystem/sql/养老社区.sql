-- 养老社区管理系统（MySQL 8.x）
-- 功能：管理员管理护工和老人；护工管理老人信息、床位/房间、健康档案、护理记录
-- 包含：表、索引、视图、存储过程、触发器 + 每张表10条演示数据

DROP DATABASE IF EXISTS yanglao_community;
CREATE DATABASE yanglao_community DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE yanglao_community;

-- 1) 管理员
CREATE TABLE t_admin (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  real_name VARCHAR(50),
  phone VARCHAR(20),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2) 护工（可注册）
CREATE TABLE t_caregiver (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  name VARCHAR(50) NOT NULL,
  gender ENUM('男','女','其他') DEFAULT '其他',
  phone VARCHAR(20),
  id_card VARCHAR(30),
  status ENUM('启用','禁用') NOT NULL DEFAULT '启用',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE INDEX idx_caregiver_status ON t_caregiver(status);

-- 3) 房间
CREATE TABLE t_room (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  building VARCHAR(50) NOT NULL,
  floor_no INT NOT NULL,
  room_no VARCHAR(20) NOT NULL,
  room_type ENUM('单人间','双人间','多人间') NOT NULL DEFAULT '双人间',
  bed_count INT NOT NULL,
  status ENUM('正常','维修') NOT NULL DEFAULT '正常',
  UNIQUE KEY uk_room (building, floor_no, room_no)
) ENGINE=InnoDB;

-- 4) 床位
CREATE TABLE t_bed (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  room_id BIGINT NOT NULL,
  bed_no VARCHAR(20) NOT NULL,
  status ENUM('空闲','占用','维修') NOT NULL DEFAULT '空闲',
  UNIQUE KEY uk_bed (room_id, bed_no),
  CONSTRAINT fk_bed_room FOREIGN KEY (room_id) REFERENCES t_room(id)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_bed_status ON t_bed(status);

-- 5) 老人
CREATE TABLE t_elder (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  gender ENUM('男','女','其他') DEFAULT '其他',
  birthday DATE,
  id_card VARCHAR(30) UNIQUE,
  phone VARCHAR(20),
  emergency_contact VARCHAR(50),
  emergency_phone VARCHAR(20),
  check_in_date DATE,
  status ENUM('在住','退住') NOT NULL DEFAULT '在住',
  caregiver_id BIGINT,
  bed_id BIGINT,
  note VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_elder_caregiver FOREIGN KEY (caregiver_id) REFERENCES t_caregiver(id)
    ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT fk_elder_bed FOREIGN KEY (bed_id) REFERENCES t_bed(id)
    ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE INDEX idx_elder_status ON t_elder(status);
CREATE INDEX idx_elder_caregiver ON t_elder(caregiver_id);
CREATE INDEX idx_elder_bed ON t_elder(bed_id);

-- 6) 健康档案（体征）
CREATE TABLE t_health_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  elder_id BIGINT NOT NULL,
  caregiver_id BIGINT,
  record_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  blood_pressure VARCHAR(20),
  heart_rate INT,
  temperature DECIMAL(4,1),
  blood_sugar DECIMAL(5,2),
  remark VARCHAR(255),
  CONSTRAINT fk_health_elder FOREIGN KEY (elder_id) REFERENCES t_elder(id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_health_caregiver FOREIGN KEY (caregiver_id) REFERENCES t_caregiver(id)
    ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE INDEX idx_health_elder_date ON t_health_record(elder_id, record_date);

-- 7) 护理记录
CREATE TABLE t_nursing_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  elder_id BIGINT NOT NULL,
  caregiver_id BIGINT,
  record_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  content TEXT NOT NULL,
  remark VARCHAR(255),
  CONSTRAINT fk_nursing_elder FOREIGN KEY (elder_id) REFERENCES t_elder(id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_nursing_caregiver FOREIGN KEY (caregiver_id) REFERENCES t_caregiver(id)
    ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE INDEX idx_nursing_elder_time ON t_nursing_record(elder_id, record_time);

-- 8) 操作日志（触发器写入，便于答辩）
CREATE TABLE t_audit_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  actor_type ENUM('ADMIN','CAREGIVER','SYSTEM') NOT NULL,
  actor_id BIGINT,
  action VARCHAR(50) NOT NULL,
  entity VARCHAR(50) NOT NULL,
  entity_id BIGINT,
  detail VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE INDEX idx_audit_entity ON t_audit_log(entity, entity_id);

-- =========================
-- 视图
-- =========================

-- 老人床位房间综合信息视图
CREATE OR REPLACE VIEW v_elder_bed_room AS
SELECT
  e.id AS elder_id,
  e.name AS elder_name,
  e.gender,
  e.status AS elder_status,
  e.caregiver_id,
  cg.name AS caregiver_name,
  b.id AS bed_id,
  b.bed_no,
  b.status AS bed_status,
  r.id AS room_id,
  r.building,
  r.floor_no,
  r.room_no,
  r.room_type
FROM t_elder e
LEFT JOIN t_caregiver cg ON e.caregiver_id = cg.id
LEFT JOIN t_bed b ON e.bed_id = b.id
LEFT JOIN t_room r ON b.room_id = r.id;

-- 房间占用统计视图
CREATE OR REPLACE VIEW v_room_occupancy AS
SELECT
  r.id AS room_id,
  r.building,
  r.floor_no,
  r.room_no,
  r.bed_count,
  SUM(CASE WHEN b.status='占用' THEN 1 ELSE 0 END) AS occupied_count,
  SUM(CASE WHEN b.status='空闲' THEN 1 ELSE 0 END) AS free_count,
  SUM(CASE WHEN b.status='维修' THEN 1 ELSE 0 END) AS repair_count
FROM t_room r
LEFT JOIN t_bed b ON b.room_id = r.id
GROUP BY r.id, r.building, r.floor_no, r.room_no, r.bed_count;

-- =========================
-- 存储过程
-- =========================
DELIMITER $$

-- 分配床位：把老人绑定到床位，并把床位设为占用
CREATE PROCEDURE sp_assign_bed(IN p_elder_id BIGINT, IN p_bed_id BIGINT)
BEGIN
  DECLARE v_bed_status VARCHAR(10);

  START TRANSACTION;

  SELECT status INTO v_bed_status FROM t_bed WHERE id = p_bed_id FOR UPDATE;

  IF v_bed_status IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '床位不存在';
  END IF;

  IF v_bed_status <> '空闲' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '床位非空闲，不能分配';
  END IF;

  -- 释放老人旧床位
  UPDATE t_bed b
  JOIN t_elder e ON e.bed_id = b.id
  SET b.status='空闲'
  WHERE e.id = p_elder_id;

  UPDATE t_elder SET bed_id = p_bed_id WHERE id = p_elder_id;
  UPDATE t_bed SET status='占用' WHERE id = p_bed_id;

  COMMIT;
END$$

-- 退住：老人状态改为退住，释放床位
CREATE PROCEDURE sp_checkout_elder(IN p_elder_id BIGINT)
BEGIN
  START TRANSACTION;

  UPDATE t_bed b
  JOIN t_elder e ON e.bed_id=b.id
  SET b.status='空闲'
  WHERE e.id=p_elder_id;

  UPDATE t_elder SET status='退住', bed_id=NULL WHERE id=p_elder_id;

  COMMIT;
END$$

DELIMITER ;

-- =========================
-- 触发器
-- =========================
DELIMITER $$

-- 老人插入/更新：如果绑定了床位，自动把床位设为占用
CREATE TRIGGER trg_elder_bed_after_ins
AFTER INSERT ON t_elder
FOR EACH ROW
BEGIN
  IF NEW.bed_id IS NOT NULL THEN
    UPDATE t_bed SET status='占用' WHERE id=NEW.bed_id AND status='空闲';
  END IF;

  INSERT INTO t_audit_log(actor_type, actor_id, action, entity, entity_id, detail)
  VALUES('SYSTEM', NULL, 'INSERT', 'ELDER', NEW.id, CONCAT('新增老人：', NEW.name));
END$$

CREATE TRIGGER trg_elder_bed_after_upd
AFTER UPDATE ON t_elder
FOR EACH ROW
BEGIN
  -- 若床位变更：释放旧床位、占用新床位
  IF (OLD.bed_id IS NOT NULL AND (NEW.bed_id IS NULL OR NEW.bed_id <> OLD.bed_id)) THEN
    UPDATE t_bed SET status='空闲' WHERE id=OLD.bed_id;
  END IF;
  IF (NEW.bed_id IS NOT NULL AND (OLD.bed_id IS NULL OR NEW.bed_id <> OLD.bed_id)) THEN
    UPDATE t_bed SET status='占用' WHERE id=NEW.bed_id AND status='空闲';
  END IF;

  INSERT INTO t_audit_log(actor_type, actor_id, action, entity, entity_id, detail)
  VALUES('SYSTEM', NULL, 'UPDATE', 'ELDER', NEW.id, '更新老人信息/床位');
END$$

-- 记录健康档案/护理记录时写审计
CREATE TRIGGER trg_health_after_ins
AFTER INSERT ON t_health_record
FOR EACH ROW
BEGIN
  INSERT INTO t_audit_log(actor_type, actor_id, action, entity, entity_id, detail)
  VALUES('CAREGIVER', NEW.caregiver_id, 'INSERT', 'HEALTH_RECORD', NEW.id, CONCAT('老人ID=', NEW.elder_id));
END$$

CREATE TRIGGER trg_nursing_after_ins
AFTER INSERT ON t_nursing_record
FOR EACH ROW
BEGIN
  INSERT INTO t_audit_log(actor_type, actor_id, action, entity, entity_id, detail)
  VALUES('CAREGIVER', NEW.caregiver_id, 'INSERT', 'NURSING_RECORD', NEW.id, CONCAT('老人ID=', NEW.elder_id));
END$$

DELIMITER ;

-- =========================
-- 初始化/演示数据（每张表10条）
-- 密码hash使用MD5：123456 -> e10adc3949ba59abbe56e057f20f883e
-- =========================

-- t_admin 10条
INSERT INTO t_admin(username, password_hash, real_name, phone) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800000000'),
('admin2', 'e10adc3949ba59abbe56e057f20f883e', '管理员二', '13800000001'),
('admin3', 'e10adc3949ba59abbe56e057f20f883e', '管理员三', '13800000002'),
('admin4', 'e10adc3949ba59abbe56e057f20f883e', '管理员四', '13800000003'),
('admin5', 'e10adc3949ba59abbe56e057f20f883e', '管理员五', '13800000004'),
('admin6', 'e10adc3949ba59abbe56e057f20f883e', '管理员六', '13800000005'),
('admin7', 'e10adc3949ba59abbe56e057f20f883e', '管理员七', '13800000006'),
('admin8', 'e10adc3949ba59abbe56e057f20f883e', '管理员八', '13800000007'),
('admin9', 'e10adc3949ba59abbe56e057f20f883e', '管理员九', '13800000008'),
('admin10','e10adc3949ba59abbe56e057f20f883e', '管理员十', '13800000009');

-- t_caregiver 10条（账号：cg1..cg10 密码：123456）
INSERT INTO t_caregiver(username, password_hash, name, gender, phone, id_card, status) VALUES
('cg1','e10adc3949ba59abbe56e057f20f883e','刘护工','男','13900000001','320101199001010011','启用'),
('cg2','e10adc3949ba59abbe56e057f20f883e','张护工','女','13900000002','320101199002020022','启用'),
('cg3','e10adc3949ba59abbe56e057f20f883e','王护工','男','13900000003','320101199003030033','启用'),
('cg4','e10adc3949ba59abbe56e057f20f883e','李护工','女','13900000004','320101199004040044','启用'),
('cg5','e10adc3949ba59abbe56e057f20f883e','赵护工','男','13900000005','320101199005050055','启用'),
('cg6','e10adc3949ba59abbe56e057f20f883e','钱护工','女','13900000006','320101199006060066','启用'),
('cg7','e10adc3949ba59abbe56e057f20f883e','孙护工','男','13900000007','320101199007070077','启用'),
('cg8','e10adc3949ba59abbe56e057f20f883e','周护工','女','13900000008','320101199008080088','启用'),
('cg9','e10adc3949ba59abbe56e057f20f883e','吴护工','男','13900000009','320101199009090099','禁用'),
('cg10','e10adc3949ba59abbe56e057f20f883e','郑护工','女','13900000010','320101199010100110','启用');

-- t_room 10条
INSERT INTO t_room(building,floor_no,room_no,room_type,bed_count,status) VALUES
('A栋',1,'101','双人间',2,'正常'),
('A栋',1,'102','双人间',2,'正常'),
('A栋',2,'201','双人间',2,'正常'),
('A栋',2,'202','双人间',2,'正常'),
('B栋',1,'101','单人间',1,'正常'),
('B栋',1,'102','多人间',4,'正常'),
('B栋',2,'201','双人间',2,'正常'),
('B栋',2,'202','双人间',2,'维修'),
('C栋',1,'101','双人间',2,'正常'),
('C栋',1,'102','单人间',1,'正常');

-- t_bed 10条（关联 room_id=1..5 各生成若干）
INSERT INTO t_bed(room_id, bed_no, status) VALUES
(1,'1号床','占用'),
(1,'2号床','空闲'),
(2,'1号床','空闲'),
(2,'2号床','空闲'),
(3,'1号床','占用'),
(3,'2号床','空闲'),
(4,'1号床','空闲'),
(5,'1号床','占用'),
(6,'1号床','空闲'),
(6,'2号床','空闲');

-- t_elder 10条（部分绑定床位、护工）
INSERT INTO t_elder(name,gender,birthday,id_card,phone,emergency_contact,emergency_phone,check_in_date,status,caregiver_id,bed_id,note) VALUES
('陈爷爷','男','1945-03-12','320201194503120011','13610000001','陈小明','13620000001','2024-01-05','在住',1,1,'高血压'),
('李奶奶','女','1948-07-21','320201194807210022','13610000002','李小红','13620000002','2024-02-10','在住',2,5,'糖尿病'),
('王爷爷','男','1950-11-02','320201195011020033','13610000003','王小刚','13620000003','2024-03-15','在住',3,8,'需定期复查'),
('赵奶奶','女','1942-01-18','320201194201180044','13610000004','赵小丽','13620000004','2024-03-20','在住',4,NULL,'未分配床位'),
('孙爷爷','男','1940-09-09','320201194009090055','13610000005','孙小强','13620000005','2024-04-01','在住',5,NULL,'待观察'),
('周奶奶','女','1952-05-30','320201195205300066','13610000006','周小玉','13620000006','2024-04-12','在住',6,NULL,''),
('吴爷爷','男','1946-12-25','320201194612250077','13610000007','吴小勇','13620000007','2024-05-08','在住',7,NULL,''),
('郑奶奶','女','1951-02-14','320201195102140088','13610000008','郑小敏','13620000008','2024-05-20','在住',8,NULL,''),
('钱爷爷','男','1944-06-06','320201194406060099','13610000009','钱小磊','13620000009','2024-06-01','在住',1,3,'需要康复训练'),
('刘奶奶','女','1947-08-08','320201194708080110','13610000010','刘小琴','13620000010','2024-06-18','在住',2,2,'');

-- t_health_record 10条（关联 elder_id 1..5）
INSERT INTO t_health_record(elder_id, caregiver_id, record_date, blood_pressure, heart_rate, temperature, blood_sugar, remark) VALUES
(1,1,'2024-07-01 09:10:00','140/90',78,36.6,5.6,'晨检'),
(1,1,'2024-07-02 09:10:00','138/88',76,36.5,5.5,'晨检'),
(2,2,'2024-07-01 09:20:00','130/85',72,36.7,7.8,'餐后血糖偏高'),
(2,2,'2024-07-02 09:20:00','128/82',70,36.6,7.2,'改善'),
(3,3,'2024-07-01 09:30:00','135/86',75,36.6,6.0,'正常'),
(3,3,'2024-07-02 09:30:00','136/87',74,36.6,6.1,'正常'),
(4,4,'2024-07-01 09:40:00','125/80',68,36.5,5.4,'正常'),
(4,4,'2024-07-02 09:40:00','124/79',67,36.5,5.3,'正常'),
(5,5,'2024-07-01 09:50:00','145/92',82,36.8,5.9,'血压偏高'),
(5,5,'2024-07-02 09:50:00','142/90',80,36.7,5.8,'注意休息');

-- t_nursing_record 10条
INSERT INTO t_nursing_record(elder_id, caregiver_id, record_time, content, remark) VALUES
(1,1,'2024-07-01 10:00:00','协助测量血压并记录',''),
(1,1,'2024-07-01 16:00:00','陪同散步20分钟','心情良好'),
(2,2,'2024-07-01 10:10:00','饮食指导：少糖少油',''),
(2,2,'2024-07-01 16:10:00','协助服药','按时服用'),
(3,3,'2024-07-01 10:20:00','康复训练：抬腿练习','10次/组'),
(3,3,'2024-07-01 16:20:00','按摩放松',''),
(4,4,'2024-07-01 10:30:00','整理床铺与房间卫生',''),
(4,4,'2024-07-01 16:30:00','陪聊30分钟','情绪稳定'),
(5,5,'2024-07-01 10:40:00','测体温并记录',''),
(5,5,'2024-07-01 16:40:00','提醒多喝水','');

-- t_audit_log 10条（演示）
INSERT INTO t_audit_log(actor_type, actor_id, action, entity, entity_id, detail) VALUES
('SYSTEM',NULL,'INIT','SYSTEM',1,'初始化数据'),
('ADMIN',1,'LOGIN','ADMIN',1,'管理员登录'),
('ADMIN',1,'VIEW','CAREGIVER',1,'查看护工列表'),
('ADMIN',1,'VIEW','ELDER',1,'查看老人列表'),
('CAREGIVER',1,'INSERT','HEALTH_RECORD',1,'录入健康数据'),
('CAREGIVER',1,'INSERT','NURSING_RECORD',1,'录入护理记录'),
('CAREGIVER',2,'INSERT','HEALTH_RECORD',2,'录入健康数据'),
('CAREGIVER',2,'INSERT','NURSING_RECORD',2,'录入护理记录'),
('SYSTEM',NULL,'TRIGGER','ELDER',1,'触发器记录'),
('SYSTEM',NULL,'TRIGGER','ELDER',2,'触发器记录');
