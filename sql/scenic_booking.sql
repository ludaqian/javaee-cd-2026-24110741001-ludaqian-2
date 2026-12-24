-- =============================================================
-- 云栖山景区预约购票系统 · 数据库脚本
-- 数据库: MySQL 5.7   字符集: utf8mb4
-- 说明: 本脚本包含建库、建表、初始配置与演示种子数据
-- 学号: 24110741001   姓名拼音: ludaqian
-- =============================================================

DROP DATABASE IF EXISTS scenic_booking;
CREATE DATABASE scenic_booking DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE scenic_booking;

-- -------------------------------------------------------------
-- 1. 景区信息（单行配置）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS scenic_info;
CREATE TABLE scenic_info (
  id            INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  name          VARCHAR(100) NOT NULL COMMENT '景区名称',
  short_name    VARCHAR(50)  DEFAULT NULL COMMENT '简称',
  level         VARCHAR(50)  DEFAULT NULL COMMENT '景区等级',
  city          VARCHAR(50)  DEFAULT NULL COMMENT '所在城市',
  address       VARCHAR(200) DEFAULT NULL COMMENT '详细地址',
  phone         VARCHAR(30)  DEFAULT NULL COMMENT '咨询电话',
  open_time     VARCHAR(30)  DEFAULT NULL COMMENT '开放时间',
  area          VARCHAR(30)  DEFAULT NULL COMMENT '景区面积',
  slogan        VARCHAR(200) DEFAULT NULL COMMENT '宣传语',
  description   TEXT         COMMENT '景区介绍',
  tips          TEXT         COMMENT '入园须知（JSON 数组）',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景区信息表';

INSERT INTO scenic_info (name, short_name, level, city, address, phone, open_time, area, slogan, description, tips)
VALUES (
  '云栖山国家森林公园', '云栖山', '国家 4A 级旅游景区', '浙江 · 杭州',
  '杭州市西湖区云栖路 88 号', '0571-8888 6688', '08:00 - 18:00', '12.6 平方公里',
  '城市近旁的天然氧吧，四季皆景',
  '云栖山国家森林公园地处杭州市西南郊，主峰海拔 682 米，森林覆盖率达 96.4%。园内古木参天、溪涧纵横，四季景色各异：春赏山花、夏避酷暑、秋观红叶、冬看雾凇。景区内保存有始建于明代的云栖古径与观音禅院，是集自然观光、人文古迹、科普研学、休闲度假于一体的综合性山地景区。',
  '["景区实行实名制分时段预约，请携带本人身份证原件入园","每日最大承载量 8000 人次，达到上限将启动限流","山区天气多变，建议携带雨具与防滑登山鞋","园区内禁止明火、禁止携带宠物（导盲犬除外）"]'
);

-- -------------------------------------------------------------
-- 2. 门票
-- -------------------------------------------------------------
DROP TABLE IF EXISTS ticket;
CREATE TABLE ticket (
  id            VARCHAR(20)  NOT NULL COMMENT '门票编号',
  name          VARCHAR(100) NOT NULL COMMENT '门票名称',
  category      VARCHAR(30)  DEFAULT NULL COMMENT '票种分类（全价票/优惠票/套票/年卡）',
  price         DECIMAL(10,2) NOT NULL COMMENT '单价（元）',
  tag           VARCHAR(30)  DEFAULT '' COMMENT '标签',
  is_hot        TINYINT(1)   DEFAULT 0 COMMENT '是否热门',
  status        TINYINT(1)   DEFAULT 1 COMMENT '状态：1 上架 0 下架',
  description   VARCHAR(255) DEFAULT NULL COMMENT '适用说明',
  stock         INT          DEFAULT 0 COMMENT '库存',
  per_order_limit INT        DEFAULT 1 COMMENT '单笔限购数量',
  time_slots    VARCHAR(255) DEFAULT NULL COMMENT '可约时段（JSON 数组）',
  need          VARCHAR(100) DEFAULT NULL COMMENT '入园凭证要求',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门票表';

INSERT INTO ticket (id, name, category, price, tag, is_hot, status, description, stock, per_order_limit, time_slots, need) VALUES
('t1','成人票','全价票',98.00,'热销',1,1,'适用于 18 周岁（含）至 60 周岁（不含）游客',9999,5,'["08:00-10:00","10:00-12:00","12:00-14:00","14:00-16:00","16:00-18:00"]','身份证原件'),
('t2','学生票','优惠票',49.00,'',0,1,'全日制大中小学生凭有效学生证购买',600,2,'["08:00-10:00","10:00-12:00","12:00-14:00","14:00-16:00","16:00-18:00"]','身份证 + 学生证'),
('t3','亲子套票（1 大 1 小）','套票',128.00,'推荐',1,1,'含 1 名成人 + 1 名 1.2m 以下儿童，赠观光车车票',300,2,'["08:00-10:00","10:00-12:00","12:00-14:00","14:00-16:00","16:00-18:00"]','身份证原件'),
('t4','长者 / 儿童票','优惠票',30.00,'',0,1,'60 周岁以上长者或身高 1.2-1.4m 儿童',400,2,'["08:00-10:00","10:00-12:00","12:00-14:00","14:00-16:00","16:00-18:00"]','身份证 / 户口本'),
('t5','双人畅游套票','套票',188.00,'含观光车',1,1,'2 名成人同行，含景区观光车往返与导览手册',200,1,'["08:00-10:00","10:00-12:00","12:00-14:00","14:00-16:00","16:00-18:00"]','身份证原件'),
('t6','年卡 · 无限次','年卡',298.00,'已下架',0,0,'全年不限次入园（法定节假日除外），需人脸录入',100,1,'["全天"]','身份证 + 人脸录入');

-- -------------------------------------------------------------
-- 3. 每日库存（按游玩日期）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS inventory;
CREATE TABLE inventory (
  id          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  visit_date  DATE         NOT NULL COMMENT '游玩日期',
  total       INT          NOT NULL DEFAULT 0 COMMENT '当日可约总量',
  used        INT          NOT NULL DEFAULT 0 COMMENT '已预约占用量',
  PRIMARY KEY (id),
  UNIQUE KEY uk_date (visit_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日库存表';

-- -------------------------------------------------------------
-- 4. 订单
-- -------------------------------------------------------------
DROP TABLE IF EXISTS orders;
CREATE TABLE orders (
  id            INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_no      VARCHAR(30)  NOT NULL COMMENT '订单号',
  scenic_name   VARCHAR(100) DEFAULT NULL COMMENT '景区名称',
  ticket_id     VARCHAR(20)  DEFAULT NULL COMMENT '关联门票编号',
  ticket_name   VARCHAR(100) DEFAULT NULL COMMENT '门票名称（快照）',
  visit_date    DATE         NOT NULL COMMENT '游玩日期',
  time_slot     VARCHAR(30)  DEFAULT NULL COMMENT '预约时段',
  qty           INT          NOT NULL DEFAULT 1 COMMENT '购票数量',
  price         DECIMAL(10,2) NOT NULL COMMENT '单价（快照）',
  amount        DECIMAL(10,2) NOT NULL COMMENT '订单金额',
  status        VARCHAR(20)  NOT NULL DEFAULT 'pending' COMMENT '状态：pending 待支付 / booked 已预约 / verified 已核销 / cancelled 已取消',
  contact_name  VARCHAR(50)  DEFAULT NULL COMMENT '联系人姓名',
  contact_phone VARCHAR(20)  DEFAULT NULL COMMENT '联系人手机号',
  created_at    DATETIME     DEFAULT NULL COMMENT '下单时间',
  paid_at       DATETIME     DEFAULT NULL COMMENT '支付时间',
  verified_at   DATETIME     DEFAULT NULL COMMENT '核销时间',
  verifier      VARCHAR(50)  DEFAULT NULL COMMENT '核销人',
  gate          VARCHAR(20)  DEFAULT NULL COMMENT '入园闸口',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_visit_date (visit_date),
  KEY idx_status (status),
  KEY idx_contact_phone (contact_phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- -------------------------------------------------------------
-- 5. 订单实名游客明细（一张订单对应多名游客）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS order_visitor;
CREATE TABLE order_visitor (
  id          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_no    VARCHAR(30)  NOT NULL COMMENT '订单号',
  seq         INT          NOT NULL DEFAULT 1 COMMENT '游客序号',
  name        VARCHAR(50)  NOT NULL COMMENT '游客姓名',
  idcard      VARCHAR(30)  NOT NULL COMMENT '身份证号',
  PRIMARY KEY (id),
  KEY idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单实名游客明细表';

-- -------------------------------------------------------------
-- 6. 景点
-- -------------------------------------------------------------
DROP TABLE IF EXISTS spot;
CREATE TABLE spot (
  id          VARCHAR(20)  NOT NULL COMMENT '景点编号',
  name        VARCHAR(100) NOT NULL COMMENT '景点名称',
  category    VARCHAR(30)  DEFAULT NULL COMMENT '景点分类',
  coord_x     DECIMAL(5,1) DEFAULT NULL COMMENT '地图横坐标（百分比）',
  coord_y     DECIMAL(5,1) DEFAULT NULL COMMENT '地图纵坐标（百分比）',
  color_key   INT          DEFAULT 0 COMMENT '配图配色序号',
  is_hot      TINYINT(1)   DEFAULT 0 COMMENT '是否热门',
  description TEXT         COMMENT '景点介绍',
  audio_intro TEXT         COMMENT '语音导览文案',
  tips        VARCHAR(255) DEFAULT NULL COMMENT '游览提示',
  duration    VARCHAR(30)  DEFAULT NULL COMMENT '建议游览时长',
  open_time   VARCHAR(30)  DEFAULT NULL COMMENT '开放时间',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景点表';

INSERT INTO spot (id, name, category, coord_x, coord_y, color_key, is_hot, description, audio_intro, tips, duration, open_time) VALUES
('s1','云栖古径','人文古迹',14.0,60.0,0,1,'始建于明代万历年间，全长 1.8 公里的青石板古道。古径两侧古木参天，树龄多在二百年以上，沿途可见摩崖石刻七处。','各位游客您好，您现在所在的位置是云栖古径。这条古道始建于明代万历年间，全长一点八公里，是昔日香客前往山顶观音禅院的必经之路。脚下的青石板已被岁月磨得温润光滑，两侧的古树遮天蔽日，盛夏时节这里比市区低五到六摄氏度，是名副其实的天然氧吧。','雨后石板湿滑，建议穿防滑鞋；古道全程步行约 25 分钟。','约 25 分钟','07:30 - 18:00'),
('s2','飞云瀑布','自然景观',30.0,34.0,1,1,'落差 62 米的三叠瀑布，雨季水声如雷、气势磅礴，旱季则如银链垂空。瀑布下方形成深潭，常年水温 14℃。','前方传来阵阵水声，飞云瀑布到了。瀑布落差六十二米，分三级跌落，雨季时水量充沛，声如奔雷；枯水期则如一缕银链悬于崖壁。潭边负氧离子浓度每立方厘米高达三万个，请您在此深呼吸，感受一下山林的清新。','观景台地面湿滑，请勿翻越护栏下水。','约 20 分钟','08:00 - 17:30'),
('s3','望岳台','观景平台',52.0,18.0,2,1,'海拔 682 米的主峰观景台，可俯瞰整座城市与钱塘江。日出与云海的最佳观赏点。','欢迎登上海拔六百八十二米的望岳台。这里是云栖山的最高点，天气晴好时可以远眺钱塘江与城市天际线。清晨五点半到六点半之间，常能看到云海翻涌的奇观，许多摄影爱好者专程为此而来。','山顶风大温差明显，建议携带外套。','约 30 分钟','全天'),
('s4','竹海听风','自然景观',38.0,52.0,3,0,'占地 300 余亩的毛竹林，竹径通幽，风过如涛。设有竹林茶室与科普解说牌。','现在您步入的是三百亩毛竹林。风吹竹叶，沙沙作响，古人称之为竹涛。竹子的生长速度极快，旺季一昼夜可以长高八十厘米。竹林深处设有茶室，您可以坐下来，用山泉水泡一壶本地的云雾茶。','请勿攀折竹笋，竹林内禁止吸烟。','约 20 分钟','08:00 - 18:00'),
('s5','镜湖泛舟','游乐项目',60.0,46.0,4,1,'水面 4.6 万平方米的高山湖泊，提供脚踏船与电动游船。湖心亭可远望山影。','眼前这汪碧水就是镜湖，因水面平静如镜而得名。您可以选择脚踏船或电动游船，环湖一周大约二十分钟。秋季湖畔的红枫倒映水中，是景区最受欢迎的拍照点之一。','游船项目 60 元 / 30 分钟，儿童须由成人陪同。','约 30 分钟','08:30 - 17:00'),
('s6','石林奇观','地质景观',72.0,30.0,5,0,'典型的喀斯特石芽地貌，怪石嶙峋、形态各异，被誉为"城市边上的小石林"。','这片奇特的石头来自两亿年前的石灰岩地层，经过流水长期的溶蚀，形成了眼前石芽林立的景观。仔细看，这些石头有的像猛兽，有的像老僧入定，您可以发挥想象，为它们起个名字。','石林内道路狭窄，请照看好老人与儿童。','约 25 分钟','08:00 - 17:30'),
('s7','观音禅院','人文古迹',46.0,70.0,0,0,'始建于南宋的千年古刹，现存建筑为清光绪年间重修。院内有一株 800 年古银杏。','观音禅院始建于南宋淳熙年间，现存殿宇为清代光绪年间重修。院中这棵银杏树已有八百岁高龄，每到十一月中旬，满树金黄，落叶铺地，是景区秋季最动人的景致。','院内请保持安静，请勿在殿内拍照。','约 20 分钟','06:30 - 17:00'),
('s8','索道上站','服务设施',86.0,62.0,2,0,'全长 1480 米的观光索道，单程运行 12 分钟，可直达主峰望岳台。','这里是观光索道的上站。索道全长一千四百八十米，单程运行约十二分钟，沿途可以俯瞰整片竹海与山谷。缆车封闭运行，请您安心乘坐，不要向外抛掷物品。','索道往返 80 元 / 人，遇 6 级以上大风或雷雨天气停运。','约 15 分钟','08:30 - 16:30');

-- -------------------------------------------------------------
-- 7. 景区服务设施
-- -------------------------------------------------------------
DROP TABLE IF EXISTS facility;
CREATE TABLE facility (
  id        VARCHAR(20)  NOT NULL COMMENT '设施编号',
  type      VARCHAR(20)  NOT NULL COMMENT '类型：wc 卫生间 / park 停车场 / center 游客中心 / med 医疗点 / food 餐饮',
  name      VARCHAR(50)  NOT NULL COMMENT '设施名称',
  coord_x   DECIMAL(5,1) DEFAULT NULL,
  coord_y   DECIMAL(5,1) DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务设施表';

INSERT INTO facility (id, type, name, coord_x, coord_y) VALUES
('f1','wc','卫生间',24.0,50.0),('f2','wc','卫生间',66.0,36.0),('f3','wc','卫生间',48.0,82.0),
('f4','park','停车场',8.0,88.0),('f5','park','停车场',90.0,84.0),('f6','center','游客中心',50.0,92.0),
('f7','med','医疗点',34.0,22.0),('f8','food','餐饮服务',70.0,56.0);

-- -------------------------------------------------------------
-- 8. 公告通知
-- -------------------------------------------------------------
DROP TABLE IF EXISTS notice;
CREATE TABLE notice (
  id          VARCHAR(20)  NOT NULL COMMENT '公告编号',
  title       VARCHAR(200) NOT NULL COMMENT '标题',
  type        VARCHAR(20)  DEFAULT NULL COMMENT '类型（限流/闭园/预约/活动/须知）',
  is_top      TINYINT(1)   DEFAULT 0 COMMENT '是否置顶',
  publish_date DATE         NOT NULL COMMENT '发布日期',
  author      VARCHAR(50)  DEFAULT NULL COMMENT '发布部门',
  content     TEXT         COMMENT '正文',
  PRIMARY KEY (id),
  KEY idx_publish_date (publish_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告通知表';

-- -------------------------------------------------------------
-- 9. 后台用户（管理员 / 检票员）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
  id        VARCHAR(20)  NOT NULL COMMENT '用户编号',
  username  VARCHAR(50)  NOT NULL COMMENT '登录名',
  password  VARCHAR(100) NOT NULL COMMENT '密码（演示环境为明文，生产环境须加密存储）',
  name      VARCHAR(50)  NOT NULL COMMENT '姓名',
  role      VARCHAR(20)  NOT NULL COMMENT '角色：admin 管理员 / checker 检票员',
  phone     VARCHAR(20)  DEFAULT NULL,
  status    TINYINT(1)   DEFAULT 1 COMMENT '状态：1 启用 0 停用',
  gate      VARCHAR(20)  DEFAULT '-' COMMENT '负责闸口',
  perms     VARCHAR(255) DEFAULT NULL COMMENT '权限标识集合（JSON 数组）',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台用户表';

INSERT INTO sys_user (id, username, password, name, role, phone, status, gate, perms) VALUES
('u1','admin','123456','陈管理','admin','13800000001',1,'-','["dashboard","ticket","inventory","order","reserve","spot","notice","user","setting"]'),
('u2','checker01','123456','张检票','checker','13800000002',1,'南门','["scan","manual","record"]'),
('u3','checker02','123456','李检票','checker','13800000003',1,'北门','["scan","manual","record"]'),
('u4','checker03','123456','王检票','checker','13800000004',0,'东门','["scan"]');

-- -------------------------------------------------------------
-- 10. 游客（前台注册用户）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS visitor;
CREATE TABLE visitor (
  id        VARCHAR(20)  NOT NULL,
  username  VARCHAR(50)  NOT NULL COMMENT '登录名（手机号）',
  password  VARCHAR(100) NOT NULL,
  name      VARCHAR(50)  NOT NULL,
  phone     VARCHAR(20)  DEFAULT NULL,
  idcard    VARCHAR(30)  DEFAULT NULL COMMENT '身份证号',
  is_real   TINYINT(1)   DEFAULT 0 COMMENT '是否实名认证',
  PRIMARY KEY (id),
  UNIQUE KEY uk_v_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='游客表';

INSERT INTO visitor (id, username, password, name, phone, idcard, is_real) VALUES
('v1','13812345678','123456','张伟','13812345678','330106199203154217',1),
('v2','13912345678','123456','王强','13912345678','330106198801127755',1);

-- -------------------------------------------------------------
-- 11. 系统设置（键值对）
-- -------------------------------------------------------------
DROP TABLE IF EXISTS sys_setting;
CREATE TABLE sys_setting (
  `key`   VARCHAR(50)  NOT NULL COMMENT '设置项',
  `value` VARCHAR(255) DEFAULT NULL COMMENT '设置值',
  PRIMARY KEY (`key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统设置表';

INSERT INTO sys_setting (`key`, `value`) VALUES
('scenic_name','云栖山国家森林公园'),
('address','杭州市西湖区云栖路 88 号'),
('phone','0571-8888 6688'),
('open_time','08:00-18:00'),
('close_time','18:00'),
('max_per_day','8000'),
('advance_days','7'),
('max_per_order','5'),
('refund_rule','游玩日前一天 24:00 前可免费取消；游玩日当天取消收取 10% 手续费；已核销订单不可退。'),
('refund_fee','10'),
('notice_limit','3000'),
('auto_close','1'),
('route','["s1","s7","s4","s2","s6","s5","s3"]');
