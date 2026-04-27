# 培训管理系统

基于Java + Spring Boot的培训管理系统，实现培训课程管理、学员信息管理、讲师排班、在线报名与考勤跟踪等核心功能。

## 项目概述

### 主要功能模块

1. **培训资源管理**
   - 课程信息管理
   - 讲师档案管理
   - 教学资料管理
   - 培训计划制定与发布

2. **学员参与管理**（优先实现）
   - 学员在线报名
   - 课程选择
   - 课程表查询
   - 签到考勤
   - 成绩查询
   - 证书查看

3. **系统运营管理**
   - 用户权限分配
   - 通知公告推送
   - 培训数据统计
   - 系统配置

### 技术栈

- **后端框架**: Spring Boot 2.7.18
- **安全框架**: Spring Security
- **ORM框架**: Spring Data JPA
- **数据库**: MySQL 8.0
- **模板引擎**: Thymeleaf
- **前端框架**: Bootstrap 5.3
- **构建工具**: Maven
- **Java版本**: JDK 11+

## 项目结构

```
training-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/training/
│   │   │   ├── TrainingApplication.java          # 主应用类
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java           # Spring Security配置
│   │   │   │   └── DataInitializer.java          # 数据初始化
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java           # 认证控制器
│   │   │   │   ├── HomeController.java           # 首页控制器
│   │   │   │   ├── StudentController.java        # 学员控制器
│   │   │   │   ├── StudentCourseController.java  # 学员课程控制器
│   │   │   │   ├── StudentScheduleController.java# 学员课程表控制器
│   │   │   │   ├── StudentAttendanceController.java # 学员考勤控制器
│   │   │   │   └── StudentGradeController.java   # 学员成绩/证书控制器
│   │   │   ├── entity/
│   │   │   │   ├── User.java                     # 用户实体
│   │   │   │   ├── Role.java                     # 角色实体
│   │   │   │   ├── Course.java                   # 课程实体
│   │   │   │   ├── Instructor.java               # 讲师实体
│   │   │   │   ├── Schedule.java                 # 课程安排实体
│   │   │   │   ├── Enrollment.java               # 报名实体
│   │   │   │   ├── Attendance.java               # 考勤实体
│   │   │   │   ├── Grade.java                    # 成绩实体
│   │   │   │   └── Certificate.java              # 证书实体
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── RoleRepository.java
│   │   │   │   ├── CourseRepository.java
│   │   │   │   ├── InstructorRepository.java
│   │   │   │   ├── ScheduleRepository.java
│   │   │   │   ├── EnrollmentRepository.java
│   │   │   │   ├── AttendanceRepository.java
│   │   │   │   ├── GradeRepository.java
│   │   │   │   └── CertificateRepository.java
│   │   │   └── service/
│   │   │       ├── UserService.java
│   │   │       ├── CourseService.java
│   │   │       ├── EnrollmentService.java
│   │   │       ├── ScheduleService.java
│   │   │       ├── AttendanceService.java
│   │   │       ├── GradeService.java
│   │   │       ├── CertificateService.java
│   │   │       └── CustomUserDetailsService.java # 用户详情服务
│   │   ├── resources/
│   │   │   ├── application.properties            # 应用配置
│   │   │   ├── db/
│   │   │   │   └── init.sql                      # 数据库初始化脚本
│   │   │   └── templates/
│   │   │       ├── auth/
│   │   │       │   ├── login.html                # 登录页面
│   │   │       │   └── register.html             # 注册页面
│   │   │       ├── student/
│   │   │       │   ├── dashboard.html            # 学员仪表板
│   │   │       │   ├── profile.html              # 个人资料
│   │   │       │   └── change-password.html      # 修改密码
│   │   │       └── fragments/
│   │   │           └── layout.html               # 布局片段
│   │   └── webapp/
│   └── test/
├── pom.xml
└── README.md
```

## 快速开始

### 环境要求

- JDK 11 或更高版本
- MySQL 8.0 或更高版本
- Maven 3.6+

### 安装步骤

1. **克隆项目**

```bash
git clone <repository-url>
cd training-management-system
```

2. **创建数据库**

```sql
-- 在MySQL中执行
CREATE DATABASE training_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **配置数据库连接**

编辑 `src/main/resources/application.properties` 文件，根据实际情况修改数据库连接信息：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/training_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=your_password
```

4. **运行项目**

```bash
mvn spring-boot:run
```

或者使用IDE运行 `TrainingApplication.java` 类。

### 默认账户

系统启动后会自动创建以下测试账户：

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 系统管理员 |
| 学员 | student | student123 | 测试学员1 |
| 学员 | student2 | student123 | 测试学员2 |
| 讲师 | instructor | instructor123 | 测试讲师 |

### 访问系统

启动成功后，访问以下地址：

- 首页: http://localhost:8080
- 登录页: http://localhost:8080/login
- 注册页: http://localhost:8080/register

## 功能说明

### 学员功能

1. **登录/注册**
   - 新用户可以注册成为学员
   - 已有用户可以直接登录

2. **课程中心**
   - 浏览所有已发布的课程
   - 按关键词搜索课程
   - 按分类筛选课程
   - 查看课程详情

3. **我的课程**
   - 查看已报名的课程
   - 进行中的课程
   - 已完成的课程

4. **课程表**
   - 查看本周课程安排
   - 查看特定课程的详细安排
   - 查看今日课程

5. **考勤管理**
   - 查看各课程的考勤记录
   - 统计出勤率
   - 今日签到

6. **成绩查询**
   - 查看各课程的成绩详情
   - 查看平均分和最终成绩

7. **我的证书**
   - 查看已获得的证书
   - 证书验证功能

8. **个人中心**
   - 查看和修改个人信息
   - 修改登录密码

## 数据库设计

### 主要数据表

| 表名 | 说明 |
|------|------|
| users | 用户表 |
| roles | 角色表 |
| user_roles | 用户角色关联表 |
| courses | 课程表 |
| instructors | 讲师表 |
| schedules | 课程安排表 |
| enrollments | 报名记录表 |
| attendances | 考勤记录表 |
| grades | 成绩表 |
| certificates | 证书表 |

### 角色定义

- `ROLE_ADMIN` - 系统管理员
- `ROLE_INSTRUCTOR` - 讲师
- `ROLE_STUDENT` - 学员

## 开发说明

### 添加新功能

1. **创建实体类** - 在 `com.training.entity` 包下创建
2. **创建Repository** - 在 `com.training.repository` 包下创建
3. **创建Service** - 在 `com.training.service` 包下创建
4. **创建Controller** - 在 `com.training.controller` 包下创建
5. **创建页面** - 在 `src/main/resources/templates` 下创建

### 代码规范

- 使用 Lombok 简化实体类
- 遵循 Spring Boot 命名规范
- Controller 层负责页面跳转和参数校验
- Service 层负责业务逻辑
- Repository 层负责数据访问

## 许可证

详见 LICENSE 文件。

## 联系方式

如有问题或建议，请通过以下方式联系：

- 邮箱: support@training.com
- 项目主页: [GitHub Repository]

---

**注意**: 这是一个开发版本，请在生产环境中修改默认密码和敏感配置。