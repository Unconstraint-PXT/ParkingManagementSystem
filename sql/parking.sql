-- 停车场车辆管理系统 数据库初始化脚本
-- 数据库：停车场管理
-- 系统登录账号：admin / 123456
-- 数据库连接账号（DBUtil）：parking_app / 123456

IF DB_ID(N'停车场管理') IS NULL
    CREATE DATABASE [停车场管理];
GO

USE [停车场管理];
GO

IF OBJECT_ID(N'dbo.系统用户', N'U') IS NULL
BEGIN
    CREATE TABLE 系统用户 (
        用户编号 INT IDENTITY(1,1) PRIMARY KEY,
        用户名   VARCHAR(30) NOT NULL UNIQUE,
        密码     VARCHAR(100) NOT NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.车主信息', N'U') IS NULL
BEGIN
    CREATE TABLE 车主信息 (
        车主编号 VARCHAR(20) PRIMARY KEY,
        车主姓名 NVARCHAR(20) NOT NULL,
        联系电话 VARCHAR(20) NULL,
        联系地址 NVARCHAR(100) NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.车辆信息', N'U') IS NULL
BEGIN
    CREATE TABLE 车辆信息 (
        车牌号码 VARCHAR(20) PRIMARY KEY,
        车辆类型 NVARCHAR(20) NULL,
        车辆颜色 NVARCHAR(10) NULL,
        车主编号 VARCHAR(20) NOT NULL,
        CONSTRAINT FK_车辆_车主 FOREIGN KEY (车主编号)
            REFERENCES 车主信息 (车主编号)
    );
END;
GO

IF OBJECT_ID(N'dbo.停车场信息', N'U') IS NULL
BEGIN
    CREATE TABLE 停车场信息 (
        记录编号 INT PRIMARY KEY,
        总车位数 INT NOT NULL,
        剩余车位 INT NOT NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.进出记录', N'U') IS NULL
BEGIN
    CREATE TABLE 进出记录 (
        记录ID   INT IDENTITY(1,1) PRIMARY KEY,
        车牌号码 VARCHAR(20) NOT NULL,
        进场时间 DATETIME NOT NULL,
        出场时间 DATETIME NULL,
        停车时长 INT NULL,           -- 单位：分钟，由触发器计算
        停放状态 NVARCHAR(10) NULL,  -- 由触发器维护
        CONSTRAINT FK_进出记录_车辆 FOREIGN KEY (车牌号码)
            REFERENCES 车辆信息 (车牌号码),
        CONSTRAINT CK_时长检查 CHECK (停车时长 IS NULL OR 停车时长 >= 0)
    );
END;
GO

-- 触发器：按集合计算停车时长与停放状态
IF OBJECT_ID(N'dbo.TR_进出记录_时长状态', N'TR') IS NULL
BEGIN
    EXEC(N'
    CREATE TRIGGER TR_进出记录_时长状态
    ON 进出记录
    AFTER INSERT, UPDATE
    AS
    BEGIN
        SET NOCOUNT ON;

        UPDATE 进出记录
        SET 停车时长 = DATEDIFF(MINUTE, inserted.进场时间, inserted.出场时间),
            停放状态 = CASE
                WHEN inserted.出场时间 IS NULL THEN N''停放中''
                ELSE N''已离场''
            END
        FROM 进出记录
        INNER JOIN inserted
            ON 进出记录.记录ID = inserted.记录ID;
    END;');
END;
GO

-- 初始数据：系统用户、车位容量、车主与车辆档案
IF NOT EXISTS (SELECT 1 FROM 系统用户 WHERE 用户名 = 'admin')
    INSERT INTO 系统用户 (用户名, 密码) VALUES ('admin', '123456');
GO

IF NOT EXISTS (SELECT 1 FROM 停车场信息 WHERE 记录编号 = 1)
    INSERT INTO 停车场信息 (记录编号, 总车位数, 剩余车位) VALUES (1, 20, 18);
GO

IF NOT EXISTS (SELECT 1 FROM 车主信息 WHERE 车主编号 = 'O001')
BEGIN
    INSERT INTO 车主信息 (车主编号, 车主姓名, 联系电话, 联系地址) VALUES
    ('O001', N'张三', '13800000001', N'德阳罗江'),
    ('O002', N'李四', '13800000002', N'德阳旌阳'),
    ('O003', N'王五', '13800000003', N'成都');
END;
GO

IF NOT EXISTS (SELECT 1 FROM 车辆信息 WHERE 车牌号码 = '川F11111')
BEGIN
    INSERT INTO 车辆信息 (车牌号码, 车辆类型, 车辆颜色, 车主编号) VALUES
    ('川F11111', N'轿车', N'白色', 'O001'),
    ('川F22222', N'SUV',  N'黑色', 'O002'),
    ('川F33333', N'轿车', N'灰色', 'O003');
END;
GO

-- 初始进出记录：只写进场时间和出场时间，时长与状态由触发器自动补全
IF NOT EXISTS (SELECT 1 FROM 进出记录)
BEGIN
    INSERT INTO 进出记录 (车牌号码, 进场时间, 出场时间) VALUES
    ('川F11111', '2026-12-21 08:30:00', NULL),
    ('川F22222', '2026-12-21 09:10:00', '2026-12-21 11:40:00'),
    ('川F33333', '2026-12-21 10:20:00', '2026-12-21 13:05:00'),
    ('川F22222', '2026-12-21 15:10:00', NULL);
END;
GO

-- 程序连接账号：仅授予读写权限
IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'parking_app')
    CREATE LOGIN parking_app WITH PASSWORD = N'123456';
GO

USE [停车场管理];
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'parking_app')
    CREATE USER parking_app FOR LOGIN parking_app;
GO

ALTER ROLE db_datareader ADD MEMBER parking_app;
ALTER ROLE db_datawriter ADD MEMBER parking_app;
GO

PRINT N'停车场管理 数据库初始化完成。';
GO
