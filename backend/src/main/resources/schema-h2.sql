DROP TABLE IF EXISTS update_record;
DROP TABLE IF EXISTS announcement;
DROP TABLE IF EXISTS study_exp;
DROP TABLE IF EXISTS work_exp;
DROP TABLE IF EXISTS batch_record;
DROP TABLE IF EXISTS collection_batch;
DROP TABLE IF EXISTS dict;
DROP TABLE IF EXISTS user;

CREATE TABLE user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  job_no VARCHAR(30) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  name VARCHAR(20) NOT NULL,
  college VARCHAR(50) NOT NULL,
  gender VARCHAR(6),
  politics VARCHAR(30),
  highest_edu VARCHAR(50),
  campus VARCHAR(30),
  office_addr VARCHAR(100),
  phone VARCHAR(30),
  email VARCHAR(100),
  age INT,
  cert_img VARCHAR(255),
  life_imgs TEXT,
  role VARCHAR(20) DEFAULT 'COUNSELOR',
  create_time DATETIME DEFAULT NOW(),
  update_time DATETIME DEFAULT NOW()
);

CREATE TABLE collection_batch (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  batch_name VARCHAR(100) NOT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  is_open TINYINT DEFAULT 1,
  create_time DATETIME DEFAULT NOW()
);

CREATE TABLE batch_record (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  batch_id BIGINT NOT NULL,
  status TINYINT NOT NULL,
  reject_reason TEXT,
  submit_time DATETIME NULL
);

CREATE TABLE work_exp (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  unit VARCHAR(100),
  start_date DATE,
  end_date DATE,
  work_type VARCHAR(30),
  student_type VARCHAR(30),
  student_count INT,
  grade VARCHAR(50)
);

CREATE TABLE study_exp (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  edu_type VARCHAR(50),
  school VARCHAR(100),
  major VARCHAR(50),
  in_date DATE,
  out_date DATE
);

CREATE TABLE update_record (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  change_content TEXT,
  status TINYINT,
  reject_reason TEXT,
  create_time DATETIME DEFAULT NOW()
);

CREATE TABLE announcement (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(120) NOT NULL,
  content TEXT,
  level VARCHAR(20) DEFAULT 'info',
  is_top TINYINT DEFAULT 0,
  publish_time DATETIME DEFAULT NOW()
);

CREATE TABLE dict (
  id INT AUTO_INCREMENT PRIMARY KEY,
  type VARCHAR(20),
  label VARCHAR(50),
  value VARCHAR(50)
);

CREATE INDEX idx_user_role ON user(role);
CREATE INDEX idx_user_college ON user(college);
CREATE INDEX idx_user_edu ON user(highest_edu);
CREATE INDEX idx_user_politics ON user(politics);
CREATE INDEX idx_user_campus ON user(campus);
CREATE INDEX idx_batch_open_time ON collection_batch(is_open, start_time, end_time);
CREATE INDEX idx_batch_record_user ON batch_record(user_id, batch_id);
CREATE INDEX idx_batch_record_status ON batch_record(status, submit_time);
CREATE INDEX idx_work_user_start ON work_exp(user_id, start_date);
CREATE INDEX idx_study_user_in ON study_exp(user_id, in_date);
CREATE INDEX idx_update_user_status ON update_record(user_id, status, create_time);
CREATE INDEX idx_update_status_time ON update_record(status, create_time);
CREATE INDEX idx_announcement_top_time ON announcement(is_top, publish_time);
CREATE INDEX idx_dict_type ON dict(type);

INSERT INTO user(job_no,password,name,college,gender,politics,highest_edu,campus,office_addr,phone,email,age,cert_img,role)
VALUES
('admin','e10adc3949ba59abbe56e057f20f883e','系统管理员','学生工作部','男','中共党员','硕士研究生','主校区','行政楼 201','028-80000001','admin@school.edu.cn',38,'/avatars/admin.svg','ADMIN'),
('1001','e10adc3949ba59abbe56e057f20f883e','张老师','A学院','女','中共党员','硕士研究生','主校区','学工楼 301','13800001001','zhang@school.edu.cn',29,'/avatars/zhang.svg','COUNSELOR');

INSERT INTO collection_batch(batch_name,start_time,end_time,is_open) VALUES
('2026 年辅导员基础信息采集','2026-07-01 00:00:00','2026-08-31 23:59:59',1),
('2026 年暑期信息核验','2026-06-01 00:00:00','2026-06-30 23:59:59',0);

INSERT INTO batch_record(user_id,batch_id,status,reject_reason) VALUES
(2,1,1,NULL),
(2,2,3,NULL);

INSERT INTO work_exp(user_id,unit,start_date,end_date,work_type,student_type,student_count,grade)
VALUES (2,'A学院学生工作办公室','2024-09-01',NULL,'专职辅导员','本科生',268,'2024级');

INSERT INTO study_exp(user_id,edu_type,school,major,in_date,out_date)
VALUES (2,'硕士研究生','示范大学','思想政治教育','2021-09-01','2024-06-30');

INSERT INTO update_record(user_id,change_content,status,reject_reason)
VALUES (2,'申请更新办公地点为学工楼 301',2,NULL);

INSERT INTO announcement(title,content,level,is_top,publish_time) VALUES
('2026 年辅导员基础信息采集已开始','请各位辅导员在截止日期前完成基础信息、照片、工作经历和学习经历维护。','urgent',1,NOW()),
('照片上传规范提醒','证件照请使用清晰正面照，生活照最多上传 5 张，单张不超过 10MB。','warn',0,NOW()),
('AI 档案助手上线','系统已上线档案完整度评分、风险提示、文本润色和业务问答能力。','info',0,NOW());

INSERT INTO dict(type,label,value) VALUES
('edu','专科','专科'),
('edu','本科','本科'),
('edu','硕士','硕士'),
('politic','中共党员','中共党员'),
('politic','中共预备党员','中共预备党员'),
('politic','共青团员','共青团员'),
('politic','群众','群众'),
('politic','民主党派','民主党派'),
('college','A学院','A学院'),
('college','B学院','B学院'),
('college','城市学院','城市学院'),
('college','信息工程学院','信息工程学院'),
('college','马克思主义学院','马克思主义学院'),
('college','学生工作部','学生工作部'),
('campus','主校区','主校区'),
('campus','南校区','南校区'),
('campus','东校区','东校区'),
('campus','西校区','西校区');
