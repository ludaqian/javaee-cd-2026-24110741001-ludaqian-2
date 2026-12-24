-- ============================================================
-- 景区门票预约与导览系统 建库 + 建表 + 初始化测试数据
-- 数据库：MySQL 8.x    字符集：utf8mb4
-- 测试账号密码统一为 123456，哈希算法：SHA256(salt + 明文)
-- ============================================================

CREATE DATABASE IF NOT EXISTS scenic_ticket
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE scenic_ticket;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS guide_route_spot;
DROP TABLE IF EXISTS guide_route;
DROP TABLE IF EXISTS guide_spot;
DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS verification_record;
DROP TABLE IF EXISTS booking_ticket;
DROP TABLE IF EXISTS booking_order;
DROP TABLE IF EXISTS ticket_type;
DROP TABLE IF EXISTS scenic_area;
DROP TABLE IF EXISTS `user`;
SET FOREIGN_KEY_CHECKS = 1;

-- 用户表：role = USER游客 / ADMIN管理员 / STAFF核销员
CREATE TABLE `user` (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username      VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password_hash CHAR(64)     NOT NULL COMMENT 'SHA256加盐哈希，禁止明文',
    salt          CHAR(32)     NOT NULL COMMENT '随机盐',
    real_name     VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    phone         VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    role          VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT 'USER游客 ADMIN管理员 STAFF核销员',
    scenic_id     BIGINT       DEFAULT NULL COMMENT '核销员所属景区，管理员可为空表示全部',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username),
    KEY idx_user_role (role, status),
    KEY idx_user_scenic (scenic_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 景区表
CREATE TABLE scenic_area (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name         VARCHAR(100) NOT NULL COMMENT '景区名称',
    city         VARCHAR(50)  NOT NULL COMMENT '所在城市',
    address      VARCHAR(200) DEFAULT NULL COMMENT '详细地址',
    open_time    VARCHAR(20)  NOT NULL DEFAULT '08:00' COMMENT '开放时间',
    close_time   VARCHAR(20)  NOT NULL DEFAULT '17:30' COMMENT '闭园时间',
    description  VARCHAR(1000) DEFAULT NULL COMMENT '景区简介',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1开放 0关闭',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_scenic_name (name),
    KEY idx_scenic_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景区表';

-- 票种表：金额使用 DECIMAL，库存扣减使用带条件的原子 UPDATE
CREATE TABLE ticket_type (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    scenic_id    BIGINT        NOT NULL COMMENT '所属景区',
    name         VARCHAR(100)  NOT NULL COMMENT '票种名称',
    price        DECIMAL(10,2) NOT NULL COMMENT '票价',
    stock        INT           NOT NULL DEFAULT 0 COMMENT '剩余库存',
    valid_from   DATE          NOT NULL COMMENT '可预约开始日期',
    valid_to     DATE          NOT NULL COMMENT '可预约结束日期',
    refund_rule  VARCHAR(500)  DEFAULT NULL COMMENT '退票规则',
    description  VARCHAR(500)  DEFAULT NULL COMMENT '使用说明',
    status       TINYINT       NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_ticket_scenic_status (scenic_id, status),
    KEY idx_ticket_stock (stock),
    KEY idx_ticket_valid (valid_from, valid_to),
    CONSTRAINT fk_ticket_scenic FOREIGN KEY (scenic_id) REFERENCES scenic_area (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门票类型表';

-- 预约订单表：order_no / verify_code 唯一索引，防止重复提交和重复核销
CREATE TABLE booking_order (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no      VARCHAR(40)   NOT NULL COMMENT '预约编号，唯一',
    verify_code   VARCHAR(40)   NOT NULL COMMENT '核销码，唯一',
    user_id       BIGINT        NOT NULL COMMENT '下单游客',
    scenic_id     BIGINT        NOT NULL COMMENT '景区',
    ticket_type_id BIGINT       NOT NULL COMMENT '票种',
    visit_date    DATE          NOT NULL COMMENT '预约游览日期',
    quantity      INT           NOT NULL COMMENT '预约张数',
    total_amount  DECIMAL(10,2) NOT NULL COMMENT '订单总额',
    contact_name  VARCHAR(50)   NOT NULL COMMENT '游客姓名',
    contact_phone VARCHAR(20)   NOT NULL COMMENT '游客手机号',
    status        TINYINT       NOT NULL DEFAULT 1 COMMENT '1待使用 2已核销 3已取消 4已过期',
    create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    UNIQUE KEY uk_verify_code (verify_code),
    KEY idx_order_user_status (user_id, status),
    KEY idx_order_scenic_date_status (scenic_id, visit_date, status),
    KEY idx_order_status (status),
    KEY idx_order_create (create_time),
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES `user` (id),
    CONSTRAINT fk_order_scenic FOREIGN KEY (scenic_id) REFERENCES scenic_area (id),
    CONSTRAINT fk_order_ticket FOREIGN KEY (ticket_type_id) REFERENCES ticket_type (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约订单表';

-- 预约门票明细表：一个订单对应一行明细（本系统一单一种票，多张数量）
CREATE TABLE booking_ticket (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_id      BIGINT        NOT NULL COMMENT '订单ID',
    order_no      VARCHAR(40)   NOT NULL COMMENT '预约编号冗余，便于核对',
    ticket_type_id BIGINT       NOT NULL COMMENT '票种ID',
    ticket_name   VARCHAR(100)  NOT NULL COMMENT '票种名称快照',
    quantity      INT           NOT NULL COMMENT '张数',
    unit_price    DECIMAL(10,2) NOT NULL COMMENT '下单时单价快照',
    subtotal      DECIMAL(10,2) NOT NULL COMMENT '小计',
    status        TINYINT       NOT NULL DEFAULT 1 COMMENT '1有效 2已核销 3已取消',
    create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_detail_order (order_id),
    KEY idx_detail_ticket (ticket_type_id),
    CONSTRAINT fk_detail_order FOREIGN KEY (order_id) REFERENCES booking_order (id),
    CONSTRAINT fk_detail_ticket FOREIGN KEY (ticket_type_id) REFERENCES ticket_type (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约门票明细表';

-- 核销记录表：整单核销方案，一个订单最多一条成功记录
CREATE TABLE verification_record (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_id      BIGINT       NOT NULL COMMENT '订单ID',
    order_no      VARCHAR(40)  NOT NULL COMMENT '预约编号',
    verify_code   VARCHAR(40)  NOT NULL COMMENT '核销码',
    scenic_id     BIGINT       NOT NULL COMMENT '核销景区',
    verifier_id   BIGINT       NOT NULL COMMENT '核销工作人员',
    verifier_name VARCHAR(50)  NOT NULL COMMENT '工作人员姓名快照',
    quantity      INT          NOT NULL COMMENT '核销数量',
    verify_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '核销时间',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_record_order (order_id),
    KEY idx_record_scenic_time (scenic_id, verify_time),
    KEY idx_record_code (verify_code),
    CONSTRAINT fk_record_order FOREIGN KEY (order_id) REFERENCES booking_order (id),
    CONSTRAINT fk_record_scenic FOREIGN KEY (scenic_id) REFERENCES scenic_area (id),
    CONSTRAINT fk_record_verifier FOREIGN KEY (verifier_id) REFERENCES `user` (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='核销记录表';

-- 景点表
CREATE TABLE guide_spot (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    scenic_id    BIGINT       NOT NULL COMMENT '所属景区',
    name         VARCHAR(100) NOT NULL COMMENT '景点名称',
    description  VARCHAR(1000) DEFAULT NULL COMMENT '景点介绍',
    suggest_time VARCHAR(50)  DEFAULT NULL COMMENT '建议游览时长',
    map_note     VARCHAR(300) DEFAULT NULL COMMENT '地图说明',
    sort_no      INT          NOT NULL DEFAULT 0 COMMENT '展示顺序',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1显示 0隐藏',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_spot_scenic (scenic_id, status, sort_no),
    CONSTRAINT fk_spot_scenic FOREIGN KEY (scenic_id) REFERENCES scenic_area (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导览景点表';

-- 游览路线表
CREATE TABLE guide_route (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    scenic_id    BIGINT       NOT NULL COMMENT '所属景区',
    name         VARCHAR(100) NOT NULL COMMENT '路线名称',
    description  VARCHAR(1000) DEFAULT NULL COMMENT '路线说明与游览建议',
    estimated_minutes INT     NOT NULL DEFAULT 0 COMMENT '预计游览分钟数',
    sort_no      INT          NOT NULL DEFAULT 0 COMMENT '展示顺序',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1显示 0隐藏',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_route_scenic (scenic_id, status, sort_no),
    CONSTRAINT fk_route_scenic FOREIGN KEY (scenic_id) REFERENCES scenic_area (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='游览路线表';

-- 路线景点关联表：step_no 表示游览顺序
CREATE TABLE guide_route_spot (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    route_id     BIGINT      NOT NULL COMMENT '路线ID',
    spot_id      BIGINT      NOT NULL COMMENT '景点ID',
    step_no      INT         NOT NULL DEFAULT 1 COMMENT '第几站',
    note         VARCHAR(300) DEFAULT NULL COMMENT '该站提示',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_route_spot (route_id, spot_id),
    KEY idx_rs_step (route_id, step_no),
    CONSTRAINT fk_rs_route FOREIGN KEY (route_id) REFERENCES guide_route (id),
    CONSTRAINT fk_rs_spot FOREIGN KEY (spot_id) REFERENCES guide_spot (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='路线景点关联表';

-- 公告表：scenic_id=0 表示全站公告
CREATE TABLE notice (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    scenic_id    BIGINT       NOT NULL DEFAULT 0 COMMENT '景区ID，0为全站公告',
    title        VARCHAR(200) NOT NULL COMMENT '标题',
    content      VARCHAR(2000) DEFAULT NULL COMMENT '内容',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1发布 0草稿',
    publish_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_notice_scenic (scenic_id, status, publish_time)
    -- scenic_id=0 表示全站公告，不建立外键以便表达全局范围
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ============================================================
-- 初始化测试数据
-- ============================================================

-- 用户：admin / staff / tourist / tourist2，密码均为 123456
INSERT INTO `user` (username, password_hash, salt, real_name, phone, role, scenic_id, status) VALUES
('admin',   '689d94da60701dd0256da6d0c3e894338c6db29e7d8a2566d8906fa407514019', 'scenic1234567890abcdef12345678', '系统管理员', '13800000001', 'ADMIN', NULL, 1),
('staff',   '689d94da60701dd0256da6d0c3e894338c6db29e7d8a2566d8906fa407514019', 'scenic1234567890abcdef12345678', '张三',       '13800000002', 'STAFF', 1, 1),
('staff2',  '689d94da60701dd0256da6d0c3e894338c6db29e7d8a2566d8906fa407514019', 'scenic1234567890abcdef12345678', '李四',       '13800000003', 'STAFF', 2, 1),
('tourist', '689d94da60701dd0256da6d0c3e894338c6db29e7d8a2566d8906fa407514019', 'scenic1234567890abcdef12345678', '王小明',     '13800000004', 'USER',  NULL, 1),
('tourist2','689d94da60701dd0256da6d0c3e894338c6db29e7d8a2566d8906fa407514019', 'scenic1234567890abcdef12345678', '赵丽',       '13800000005', 'USER',  NULL, 1);

-- 2 个景区
INSERT INTO scenic_area (name, city, address, open_time, close_time, description, status) VALUES
('青岚山风景区', '杭州市', '杭州市西湖区青岚路 1 号', '08:00', '17:30', '青岚山以云海、奇松和日出闻名，是集观光、徒步与科普于一体的国家 4A 级景区。', 1),
('碧水湖湿地公园', '苏州市', '苏州市吴中区湖滨大道 88 号', '07:30', '18:00', '碧水湖湿地公园拥有丰富的鸟类资源和环湖栈道，适合亲子游与休闲摄影。', 1);

-- 6 种门票（日期相对当前日期，保证测试数据始终处于可预约期）
INSERT INTO ticket_type (scenic_id, name, price, stock, valid_from, valid_to, refund_rule, description, status) VALUES
(1, '成人全价票',   120.00, 100, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 60 DAY), '游览前一日 18:00 前可免费退票，之后不退。', '适用于 18-60 周岁游客，凭身份证入园。', 1),
(1, '学生优惠票',    60.00,  50, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 60 DAY), '游览前一日 18:00 前可免费退票。', '凭有效学生证入园，入园时查验。', 1),
(1, '老人免票预约',   0.00,  30, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 60 DAY), '可免费取消，请提前 2 小时操作。', '65 周岁以上凭身份证预约，须成人陪同。', 1),
(2, '湿地公园成人票', 80.00,  80, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 60 DAY), '游览当日 08:00 前可退票。', '含环湖栈道与观鸟台通行权限。', 1),
(2, '亲子套票',      150.00,  40, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 60 DAY), '游览前一日可退，收取 10% 手续费。', '含 1 名成人 + 1 名儿童，儿童限 1.2 米以下。', 1),
(2, '夜游观光票',    100.00,  20, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 60 DAY), '一经预约不可退票。', '仅限每周五、周六夜场使用，18:30 后入园。', 0);

-- 若干预约订单：待使用 / 已核销 / 已取消
INSERT INTO booking_order (order_no, verify_code, user_id, scenic_id, ticket_type_id, visit_date, quantity, total_amount, contact_name, contact_phone, status, create_time) VALUES
('BK202612220001', 'VC202612220001', 4, 1, 1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 2, 240.00, '王小明', '13800000004', 1, NOW()),
('BK202612220002', 'VC202612220002', 4, 2, 4, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 1,  80.00, '王小明', '13800000004', 1, NOW()),
('BK202612220003', 'VC202612220003', 4, 1, 2, CURDATE(),                        1,  60.00, '王小明', '13800000004', 2, NOW()),
('BK202612220004', 'VC202612220004', 5, 2, 5, DATE_ADD(CURDATE(), INTERVAL 3 DAY), 2, 300.00, '赵丽',   '13800000005', 1, NOW()),
('BK202612220005', 'VC202612220005', 5, 1, 1, DATE_ADD(CURDATE(), INTERVAL 4 DAY), 1, 120.00, '赵丽',   '13800000005', 3, NOW());

-- 初始化订单中的待使用、已核销票量同步扣减库存；已取消订单不扣减
UPDATE ticket_type t
SET stock = stock - (
    SELECT COALESCE(SUM(o.quantity), 0)
    FROM booking_order o
    WHERE o.ticket_type_id = t.id
      AND o.status IN (1, 2)
);

INSERT INTO booking_ticket (order_id, order_no, ticket_type_id, ticket_name, quantity, unit_price, subtotal, status) VALUES
(1, 'BK202612220001', 1, '成人全价票',     2, 120.00, 240.00, 1),
(2, 'BK202612220002', 4, '湿地公园成人票', 1,  80.00,  80.00, 1),
(3, 'BK202612220003', 2, '学生优惠票',     1,  60.00,  60.00, 2),
(4, 'BK202612220004', 5, '亲子套票',       2, 150.00, 300.00, 1),
(5, 'BK202612220005', 1, '成人全价票',     1, 120.00, 120.00, 3);

-- 核销记录（对应订单 3）
INSERT INTO verification_record (order_id, order_no, verify_code, scenic_id, verifier_id, verifier_name, quantity, verify_time) VALUES
(3, 'BK202612220003', 'VC202612220003', 1, 1, '系统管理员', 1, NOW());

-- 导览景点
INSERT INTO guide_spot (scenic_id, name, description, suggest_time, map_note, sort_no) VALUES
(1, '迎客松观景台', '迎客松已有八百年树龄，是青岚山的标志性景观，夏季常见云海。', '30 分钟', '景区东门步行 15 分钟，台阶较多。', 1),
(1, '云海亭', '位于海拔 680 米处，是观赏日出与云海的最佳位置。', '45 分钟', '从迎客松观景台沿山脊步道上行 20 分钟。', 2),
(1, '青岚寺', '始建于唐代的古寺，寺内有明代石刻与千年银杏。', '40 分钟', '云海亭下行 10 分钟，寺前有休息区。', 3),
(2, '观鸟台', '湿地核心区观鸟点，春秋两季可见白鹭与苍鹭。', '30 分钟', '公园北门沿木栈道步行 10 分钟。', 1),
(2, '环湖栈道', '全长 3 公里的亲水栈道，沿途设置 4 处观景平台。', '60 分钟', '从观鸟台向东进入环湖栈道入口。', 2),
(2, '荷花湿地', '夏季荷花盛开，设有亲子科普解说牌。', '30 分钟', '环湖栈道中段右手边岔路。', 3);

-- 游览路线
INSERT INTO guide_route (scenic_id, name, description, estimated_minutes, sort_no) VALUES
(1, '经典半日游', '东门入园 -> 迎客松 -> 云海亭 -> 青岚寺，适合初次到访游客，全程约 4 公里。', 210, 1),
(1, '日出徒步线', '凌晨 05:30 东门出发，直达云海亭观日出，之后原路返回，注意保暖与照明。', 180, 2),
(2, '亲子休闲游', '北门入园 -> 观鸟台 -> 环湖栈道 -> 荷花湿地，路面平坦适合儿童推车。', 150, 1);

-- 路线景点关联
INSERT INTO guide_route_spot (route_id, spot_id, step_no, note) VALUES
(1, 1, 1, '拍照留念，注意台阶湿滑'),
(1, 2, 2, '补充水分，准备登山杖'),
(1, 3, 3, '寺内请保持安静'),
(2, 2, 1, '务必携带手电筒和厚外套'),
(2, 1, 2, '下山注意膝盖保护'),
(3, 4, 1, '请携带望远镜，勿投喂鸟类'),
(3, 5, 2, '栈道全程单向通行'),
(3, 6, 3, '儿童注意防水防滑');

-- 公告
INSERT INTO notice (scenic_id, title, content, status) VALUES
(0, '预约系统使用须知', '请游客使用真实姓名和手机号预约，入园时出示核销码。同一账号同一日期同一票种仅可预约一次。', 1),
(1, '青岚山日出观景提醒', '近期日出时间约为 05:50，建议预约日出徒步线的游客提前 40 分钟到达东门。', 1),
(2, '湿地公园临时闭园通知', '每周一上午进行湿地维护，部分栈道暂停开放，具体以现场公告为准。', 1);
