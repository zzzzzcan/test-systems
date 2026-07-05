/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80200
 Source Host           : localhost:3306
 Source Schema         : booksys

 Target Server Type    : MySQL
 Target Server Version : 80200
 File Encoding         : 65001

 Date: 25/06/2026 08:33:26
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for admin
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  `username` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '登录账号',
  `password` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '登录密码',
  `name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '管理员姓名',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of admin
-- ----------------------------
INSERT INTO `admin` VALUES (1, 'admin', '123456o', '', '1576676788');

-- ----------------------------
-- Table structure for book
-- ----------------------------
DROP TABLE IF EXISTS `book`;
CREATE TABLE `book`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '图书ID',
  `book_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '书名',
  `author` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '作者',
  `publisher` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '出版社',
  `publish_date` date NULL DEFAULT NULL COMMENT '出版日期',
  `category_id` int NOT NULL COMMENT '分类id，关联category.id',
  `stock` int NOT NULL DEFAULT 1 COMMENT '库存数量',
  `cover` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图片地址',
  `desc` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '图书简介',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `category_id`(`category_id` ASC) USING BTREE,
  CONSTRAINT `book_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of book
-- ----------------------------
INSERT INTO `book` VALUES (1, '活着', '余华', '作家出版社', '1993-05-01', 2, 9, 'https://img14.360buyimg.com/pop/jfs/t1/202390/35/17788/414539/61b1d057E5f58c1db/ed08fade1834dffd.png', '讲述福贵一生的苦难与活着的坚韧，经典文学作品');
INSERT INTO `book` VALUES (2, 'SpringBoot实战', 'Craig Walls', '人民邮电出版社', '2020-02-15', 3, 5, 'https://www.tup.com.cn/upload/bigbookimg2/081014-01.jpg', 'SpringBoot入门开发教程，适合后端开发者');
INSERT INTO `book` VALUES (3, '明朝那些事儿', '当年明月', '中国友谊出版公司', '2006-09-01', 4, 7, 'https://img.alicdn.com/bao/uploaded/i4/2369322973/TB1rx1hkhHI8KJjy1zbXXaxdpXa_!!0-item_pic.jpg', '通俗趣味讲解明朝三百年历史');

-- ----------------------------
-- Table structure for borrow
-- ----------------------------
DROP TABLE IF EXISTS `borrow`;
CREATE TABLE `borrow`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '借阅记录ID',
  `user_id` int NOT NULL COMMENT '读者id 关联user.id',
  `book_id` int NOT NULL COMMENT '图书id 关联book.id',
  `borrow_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '借出时间',
  `expire_time` datetime NOT NULL COMMENT '应还时间',
  `return_time` datetime NULL DEFAULT NULL COMMENT '实际归还时间，null代表未还',
  `status` tinyint NULL DEFAULT 1 COMMENT '1未归还 2已归还 3逾期未还',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `book_id`(`book_id` ASC) USING BTREE,
  CONSTRAINT `borrow_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `borrow_ibfk_2` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of borrow
-- ----------------------------
INSERT INTO `borrow` VALUES (4, 1, 1, '2026-06-20 09:20:00', '2026-07-20 09:20:00', NULL, 1);
INSERT INTO `borrow` VALUES (5, 2, 2, '2026-06-10 14:10:00', '2026-07-10 14:10:00', '2026-06-22 16:30:00', 2);
INSERT INTO `borrow` VALUES (6, 3, 3, '2026-05-01 10:00:00', '2026-06-01 10:00:00', NULL, 3);
INSERT INTO `borrow` VALUES (7, 1, 3, '2026-06-24 10:37:17', '2026-07-24 10:37:17', '2026-06-24 10:37:27', 2);
INSERT INTO `borrow` VALUES (9, 4, 2, '2026-06-24 20:22:00', '2026-07-24 20:22:00', '2026-06-24 20:29:52', 2);
INSERT INTO `borrow` VALUES (10, 4, 3, '2026-06-24 20:22:04', '2026-07-24 20:22:04', NULL, 1);
INSERT INTO `borrow` VALUES (11, 3, 2, '2026-06-25 08:26:40', '2026-07-25 08:26:40', '2026-06-25 08:26:56', 2);
INSERT INTO `borrow` VALUES (12, 3, 1, '2026-06-25 08:26:50', '2026-07-25 08:26:50', NULL, 1);

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称 文学/计算机/历史',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `category_name`(`category_name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (4, '历史人文');
INSERT INTO `category` VALUES (2, '文学小说');
INSERT INTO `category` VALUES (5, '科普读物');
INSERT INTO `category` VALUES (3, '计算机编程');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '公告标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '公告内容',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件名',
  `file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件路径',
  `file_size` bigint NULL DEFAULT NULL COMMENT '文件大小',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, '发布公告', '公告', '2026-06-24 11:01:33', '2026-06-24 11:01:33', NULL, NULL, NULL);
INSERT INTO `notice` VALUES (2, '11', '11', '2026-06-24 11:40:14', '2026-06-24 11:40:14', NULL, NULL, NULL);
INSERT INTO `notice` VALUES (3, '11', '11', '2026-06-24 15:30:56', '2026-06-24 15:30:56', '手动整合Swagger2.docx', '1782286256023.docx', 11201);
INSERT INTO `notice` VALUES (4, '11', '111', '2026-06-24 15:33:46', '2026-06-24 15:33:46', '屏幕截图 2026-06-24 151124.png', '1782286426444.png', 29581);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '读者ID',
  `username` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '账号',
  `password` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态 1正常 0禁用',
  `create_date` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `phone`(`phone` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'did', '123456o', '17886868769', '111@qq.com', 1, '2026-06-24 15:48:16');
INSERT INTO `user` VALUES (2, 'he', '123456o', '16687987976', '11@qq.com', 1, '2026-06-24 15:48:16');
INSERT INTO `user` VALUES (3, 'zhangsan', '111111', '13500135001', 'zhangsan@qq.com', 1, '2026-06-24 15:48:16');
INSERT INTO `user` VALUES (4, 'lisi', '222222', '13500135002', 'lisi@163.com', 1, '2026-06-24 15:48:16');
INSERT INTO `user` VALUES (5, 'wangwu', '333333', '13500135003', 'wangwu@qq.com', 0, '2026-06-24 15:48:16');
INSERT INTO `user` VALUES (6, 'liwang', '123456a', '18767857654', '567@163.com', 1, '2026-06-25 08:28:20');

SET FOREIGN_KEY_CHECKS = 1;
