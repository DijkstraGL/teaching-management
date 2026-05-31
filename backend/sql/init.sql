CREATE DATABASE IF NOT EXISTS teaching_management DEFAULT CHARSET utf8mb4;
USE teaching_management;

CREATE TABLE IF NOT EXISTS student (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sno VARCHAR(20) NOT NULL,
    name VARCHAR(50) NOT NULL,
    gender VARCHAR(4),
    class_name VARCHAR(100),
    phone VARCHAR(20),
    UNIQUE KEY uk_sno (sno),
    INDEX idx_student_name (name)
);

CREATE TABLE IF NOT EXISTS teacher (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tno VARCHAR(20) NOT NULL,
    name VARCHAR(50) NOT NULL,
    title VARCHAR(20),
    course VARCHAR(100),
    UNIQUE KEY uk_tno (tno),
    INDEX idx_teacher_name (name)
);

CREATE TABLE IF NOT EXISTS course (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cno VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    teacher VARCHAR(50),
    hours INT,
    time VARCHAR(50),
    UNIQUE KEY uk_cno (cno),
    INDEX idx_course_name (name)
);

CREATE TABLE IF NOT EXISTS score (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student VARCHAR(50) NOT NULL,
    course VARCHAR(100) NOT NULL,
    score INT,
    semester VARCHAR(20),
    INDEX idx_score_student (student),
    INDEX idx_score_course (course),
    INDEX idx_score_semester (semester),
    UNIQUE KEY uk_score_stu_course_sem (student, course, semester)
);

CREATE TABLE IF NOT EXISTS attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student VARCHAR(50) NOT NULL,
    course VARCHAR(100) NOT NULL,
    date DATE,
    status VARCHAR(10),
    INDEX idx_att_student (student),
    INDEX idx_att_course (course),
    INDEX idx_att_date (date)
);

-- 初始数据
INSERT INTO student (sno, name, gender, class_name, phone) VALUES
('2024001', '张三', '男', '计算机科学2024-1班', '13800001001'),
('2024002', '李四', '女', '计算机科学2024-1班', '13800001002'),
('2024003', '王五', '男', '计算机科学2024-2班', '13800001003'),
('2024004', '赵六', '女', '计算机科学2024-2班', '13800001004'),
('2024005', '孙七', '男', '软件工程2024-1班', '13800001005'),
('2024006', '周八', '女', '软件工程2024-1班', '13800001006'),
('2024007', '吴九', '男', '软件工程2024-2班', '13800001007'),
('2024008', '郑十', '女', '数据科学2024-1班', '13800001008');

INSERT INTO teacher (tno, name, title, course) VALUES
('T001', '刘教授', '教授', '高等数学'),
('T002', '陈副教授', '副教授', '数据结构'),
('T003', '杨讲师', '讲师', '操作系统'),
('T004', '黄教授', '教授', '计算机网络'),
('T005', '周讲师', '讲师', '数据库原理'),
('T006', '吴副教授', '副教授', '软件工程');

INSERT INTO course (cno, name, teacher, hours, time) VALUES
('C001', '高等数学', '刘教授', 64, '周一 8:00-10:00'),
('C002', '数据结构', '陈副教授', 48, '周二 10:00-12:00'),
('C003', '操作系统', '杨讲师', 48, '周三 14:00-16:00'),
('C004', '计算机网络', '黄教授', 56, '周四 8:00-10:00'),
('C005', '数据库原理', '周讲师', 48, '周五 10:00-12:00'),
('C006', '软件工程', '吴副教授', 40, '周一 14:00-16:00');

INSERT INTO score (student, course, score, semester) VALUES
('张三', '高等数学', 92, '2024-2025-1'),
('李四', '高等数学', 85, '2024-2025-1'),
('王五', '高等数学', 78, '2024-2025-1'),
('赵六', '数据结构', 88, '2024-2025-1'),
('孙七', '数据结构', 76, '2024-2025-1'),
('周八', '操作系统', 95, '2024-2025-1'),
('吴九', '操作系统', 67, '2024-2025-1'),
('郑十', '计算机网络', 81, '2024-2025-1'),
('张三', '数据结构', 90, '2024-2025-1'),
('李四', '数据库原理', 73, '2024-2025-1'),
('王五', '软件工程', 86, '2024-2025-1'),
('赵六', '计算机网络', 69, '2024-2025-1');

CREATE TABLE IF NOT EXISTS operation_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL COMMENT '操作用户',
    module VARCHAR(50) NOT NULL COMMENT '操作模块',
    action VARCHAR(50) NOT NULL COMMENT '操作类型',
    description VARCHAR(255) COMMENT '操作描述',
    ip VARCHAR(50) DEFAULT '127.0.0.1' COMMENT '操作IP',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_log_username (username),
    INDEX idx_log_create_time (create_time)
) COMMENT '操作日志表';

INSERT INTO attendance (student, course, date, status) VALUES
('张三', '高等数学', '2025-03-10', '出勤'),
('李四', '高等数学', '2025-03-10', '出勤'),
('王五', '高等数学', '2025-03-10', '迟到'),
('赵六', '数据结构', '2025-03-11', '出勤'),
('孙七', '数据结构', '2025-03-11', '缺勤'),
('周八', '操作系统', '2025-03-12', '请假'),
('吴九', '操作系统', '2025-03-12', '出勤'),
('郑十', '计算机网络', '2025-03-13', '出勤'),
('张三', '数据库原理', '2025-03-14', '缺勤'),
('李四', '软件工程', '2025-03-14', '出勤'),
('王五', '计算机网络', '2025-03-13', '迟到'),
('赵六', '高等数学', '2025-03-10', '出勤');

INSERT INTO operation_log (username, module, action, description, create_time) VALUES
('admin', '学生管理', '新增', '新增学生 张三', '2025-03-10 09:15:00'),
('admin', '学生管理', '修改', '修改学生 李四 信息', '2025-03-10 10:30:00'),
('admin', '教师管理', '新增', '新增教师 刘教授', '2025-03-11 08:45:00'),
('admin', '课程管理', '修改', '修改课程 高等数学 学时', '2025-03-11 14:20:00'),
('admin', '成绩管理', '新增', '录入成绩 高等数学-张三', '2025-03-12 09:00:00'),
('admin', '考勤管理', '新增', '录入考勤记录', '2025-03-12 16:00:00'),
('admin', '成绩管理', '修改', '修改成绩 数据结构-李四', '2025-03-13 11:00:00'),
('admin', '学生管理', '删除', '删除学生 测试用户', '2025-03-13 15:30:00'),
('admin', '系统认证', '登录', '用户登录系统', '2025-03-14 08:00:00'),
('admin', '考勤管理', '修改', '修改考勤状态', '2025-03-14 10:00:00'),
('admin', '教师管理', '修改', '修改教师 陈副教授 职称', '2025-03-14 14:00:00'),
('admin', '课程管理', '新增', '新增课程 人工智能导论', '2025-03-15 09:30:00');
