# 停车场车辆管理系统
课程设计项目 | Java Swing + SQL Server
## 项目介绍
本系统是面向小型停车场的车辆信息管理系统，实现车主信息管理、车辆信息登记、车辆进场出场登记、停车记录查询、车位统计等功能，配套数据库触发器自动计算停车时长。
## 技术栈
- 后端：Java Swing（GUI）
- 数据库：SQL Server
- 开发工具：IntelliJ IDEA
## 本地文件结构
ParkingManagementSystem/
├── src/
│   ├── entity/        实体类
│   ├── dao/           数据访问层
│   ├── view/          界面视图
│   ├── DBUtil.java    数据库连接工具
│   └── Main.java      程序入口
├── sql/
│   └── parking.sql    数据库建库建表、触发器脚本
├── 课程设计报告.docx   课程设计文档
├── .gitignore
└── README.md
## 登录信息
系统登录账号：
- 用户名：`admin`
- 密码：`123456`
数据库连接账号（DBUtil）：
- 数据库登录名：`parking_app`
- 密码：`123456`
## 运行说明
1. 使用 SQL Server 执行 `sql/parking.sql`，创建 `停车场管理` 数据库和数据表、触发器、系统用户
2. IDEA 导入本项目，确认 DBUtil 内数据库地址、账号密码和本机环境匹配
3. 运行 `Main.java`，弹出登录窗口即可使用
## 功能列表
- 系统用户登录验证
- 车主信息增删改查
- 车辆信息管理，绑定车主
- 车辆进场登记、出场登记
- 停车记录条件查询
- 车位数量实时统计
## 备注
- 数据库需要提前安装 SQL Server
- 报告文档为课程设计配套文档，仅供课程参考
