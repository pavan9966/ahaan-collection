-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: ahaan_collection
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `ahaan_collection`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `ahaan_collection` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `ahaan_collection`;

--
-- Table structure for table `addresses`
--

DROP TABLE IF EXISTS `addresses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `addresses` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `name` varchar(120) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `line1` varchar(255) NOT NULL,
  `line2` varchar(255) DEFAULT NULL,
  `city` varchar(100) NOT NULL,
  `state` varchar(100) NOT NULL,
  `pincode` varchar(10) NOT NULL,
  `type` varchar(20) NOT NULL DEFAULT 'SHIPPING',
  `is_default` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_address_user` (`user_id`),
  CONSTRAINT `fk_address_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `addresses`
--

LOCK TABLES `addresses` WRITE;
/*!40000 ALTER TABLE `addresses` DISABLE KEYS */;
INSERT INTO `addresses` VALUES (1,5,'Priya Menon','9845011111','14, Indiranagar 100 Feet Road','Near CMH Hospital','Bengaluru','Karnataka','560038','SHIPPING',0,'2026-12-04 21:32:38'),(2,5,'Priya Menon','9845011111','14, Indiranagar 100 Feet Road','Near CMH Hospital','Bengaluru','Karnataka','560038','BILLING',1,'2026-12-04 21:32:38'),(3,5,'priya','9990009990','hyd',NULL,'hyd','tg','500082','SHIPPING',0,'2026-12-04 21:43:48'),(4,5,'priya','9900990099','blr',NULL,'blr','blr','560035','SHIPPING',1,'2026-12-06 17:07:03'),(5,9,'GOVARDHAN','9912986211','d.no 3-86 , Gudibandivaripalem, Kollipara','KOLLIPARA','Tenali','Andhra Pradesh','522304','SHIPPING',1,'2026-12-09 12:30:31'),(6,15,'kumari','9090909191','hyd','hyd','hyd','tg','500082','SHIPPING',1,'2026-12-18 12:41:02');
/*!40000 ALTER TABLE `addresses` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `audit_logs`
--

DROP TABLE IF EXISTS `audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `admin_id` bigint DEFAULT NULL,
  `admin_email` varchar(160) DEFAULT NULL,
  `action` varchar(80) NOT NULL,
  `entity_type` varchar(80) NOT NULL,
  `entity_id` varchar(80) DEFAULT NULL,
  `details` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=194 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_logs`
--

LOCK TABLES `audit_logs` WRITE;
/*!40000 ALTER TABLE `audit_logs` DISABLE KEYS */;
INSERT INTO `audit_logs` VALUES (1,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796401143517-822','Status -> SHIPPED','2026-12-04 22:24:22'),(2,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796403027208-612','Status -> SHIPPED','2026-12-04 22:24:26'),(3,2,'catalogue@vastraboutique.in','SAVE_PRODUCT','Product','11','jeanss','2026-12-06 00:40:27'),(4,2,'catalogue@vastraboutique.in','ADD_PRODUCT_MEDIA','Product','11','http://localhost:8080/uploads/products/7933d713-599.webp','2026-12-06 00:42:22'),(5,2,'catalogue@vastraboutique.in','SAVE_PRODUCT','Product','12','shirts','2026-12-06 00:43:32'),(6,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796401143517-822','Status -> DELIVERED','2026-12-06 18:18:51'),(7,2,'catalogue@vastraboutique.in','DELETE_PRODUCT','Product','12','Deleted product','2026-12-06 18:58:41'),(8,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796582708247-498','Status -> DELIVERED','2026-12-07 00:15:55'),(9,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','1','Status -> REFUNDED','2026-12-07 00:17:05'),(10,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','1','Status -> REFUNDED','2026-12-07 00:17:09'),(11,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','1','Status -> REFUNDED','2026-12-07 00:17:10'),(12,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','1','Status -> APPROVED','2026-12-07 00:17:11'),(13,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','1','Status -> REFUNDED','2026-12-07 00:17:13'),(14,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','1','Status -> REFUNDED','2026-12-07 00:17:14'),(15,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','1','Status -> APPROVED','2026-12-07 00:17:17'),(16,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','1','Status -> REFUNDED','2026-12-07 00:17:20'),(17,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','1','Status -> APPROVED','2026-12-07 00:17:21'),(18,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','1','Status -> APPROVED','2026-12-07 00:17:31'),(19,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','1','Status -> REFUNDED','2026-12-07 00:17:33'),(20,2,'catalogue@vastraboutique.in','SAVE_PRODUCT','Product','13','t shirt','2026-12-09 09:43:20'),(21,3,'orders@vastraboutique.in','UPDATE_SUPPORT_TICKET','SupportTicket','TKT-876846','IN_PROGRESS','2026-12-09 12:35:43'),(22,3,'orders@vastraboutique.in','UPDATE_SUPPORT_TICKET','SupportTicket','TKT-876846','RESOLVED','2026-12-09 12:36:03'),(23,3,'orders@vastraboutique.in','UPDATE_SUPPORT_TICKET','SupportTicket','TKT-876846','IN_PROGRESS','2026-12-09 12:36:07'),(24,3,'orders@vastraboutique.in','UPDATE_SUPPORT_TICKET','SupportTicket','TKT-876846','IN_PROGRESS','2026-12-09 12:36:08'),(25,4,'marketing@vastraboutique.in','SAVE_COUPON','Coupon','WELCOME5','PERCENTAGE','2026-12-09 13:01:30'),(26,4,'marketing@vastraboutique.in','SAVE_CMS','BannerPage','11','free shipping on order above Rs 1,000/- | use code WELCOME5','2026-12-09 13:03:56'),(27,2,'catalogue@vastraboutique.in','SAVE_CATEGORY','Category','16','jeans','2026-12-09 13:18:41'),(28,2,'catalogue@vastraboutique.in','UPDATE_VARIANT_STOCK','Variant','1','Stock -> 10','2026-12-09 13:19:38'),(29,2,'catalogue@vastraboutique.in','UPDATE_VARIANT_STOCK','Variant','19','Stock -> 0','2026-12-09 13:19:51'),(30,2,'catalogue@vastraboutique.in','DELETE_CATEGORY','Category','16','Deleted category','2026-12-09 13:22:33'),(31,2,'catalogue@vastraboutique.in','UPDATE_VARIANT_STOCK','Variant','19','Stock -> 5','2026-12-09 13:22:53'),(32,2,'catalogue@vastraboutique.in','UPDATE_VARIANT_STOCK','Variant','19','Stock -> 15','2026-12-09 13:23:22'),(33,4,'marketing@vastraboutique.in','SAVE_CMS','BannerPage','12','welcome','2026-12-09 14:17:37'),(34,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796403027208-612','Status -> DELIVERED','2026-12-09 14:51:36'),(35,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796798695608-953','Status -> DELIVERED','2026-12-09 14:55:58'),(36,2,'catalogue@vastraboutique.in','DELETE_PRODUCT_MEDIA','ProductMedia','15','Removed media','2026-12-09 14:58:31'),(37,2,'catalogue@vastraboutique.in','UPDATE_PRODUCT','Product','13','t shirt','2026-12-09 14:58:41'),(38,2,'catalogue@vastraboutique.in','DELETE_PRODUCT_MEDIA','ProductMedia','2','Removed media','2026-12-09 15:00:15'),(39,2,'catalogue@vastraboutique.in','UPDATE_PRODUCT','Product','1','Royal Crimson Kanjeevaram Silk Saree','2026-12-09 15:00:18'),(40,4,'marketing@vastraboutique.in','SAVE_COUPON','Coupon','WELCOME5','PERCENTAGE','2026-12-09 15:01:03'),(41,4,'marketing@vastraboutique.in','SAVE_COUPON','Coupon','WELCOME10','PERCENTAGE','2026-12-09 15:01:27'),(42,4,'marketing@vastraboutique.in','SAVE_CMS','BannerPage','1','Free Fall & Pico + Express Shipping on Orders Above Rs. 1,999 | Use Code WELCOME10','2026-12-09 15:02:08'),(43,4,'marketing@vastraboutique.in','DELETE_CMS','BannerPage','12','Deleted CMS item','2026-12-09 15:02:16'),(44,4,'marketing@vastraboutique.in','DELETE_CMS','BannerPage','11','Deleted CMS item','2026-12-09 15:02:49'),(45,4,'marketing@vastraboutique.in','SAVE_CMS','BannerPage','2','Handwoven Bridal Kanjeevarams & Banarasis','2026-12-09 15:04:16'),(46,4,'marketing@vastraboutique.in','SAVE_CMS','BannerPage','2','Handwoven Bridal Kanjeevarams & Banarasis','2026-12-09 15:04:27'),(47,4,'marketing@vastraboutique.in','SAVE_CMS','BannerPage','2','Handwoven Bridal Kanjeevarams & Banarasis','2026-12-09 15:04:35'),(48,4,'marketing@vastraboutique.in','SAVE_CMS','BannerPage','2','Handwoven Bridal Kanjeevarams & Banarasis','2026-12-09 15:04:42'),(49,4,'marketing@vastraboutique.in','SAVE_CMS','BannerPage','13','Free  Shipping on Orders Above Rs. 999 | Use Code WELCOME5','2026-12-09 16:35:23'),(50,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','2','Status -> APPROVED','2026-12-09 16:49:47'),(51,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','2','Status -> REFUNDED','2026-12-09 16:49:57'),(52,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','3','Status -> APPROVED','2026-12-09 16:51:11'),(53,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','3','Status -> REFUNDED','2026-12-09 16:52:39'),(54,1,'owner@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796814810343-844','Status -> DELIVERED','2026-12-09 16:57:57'),(55,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796798835041-439','Status -> DELIVERED','2026-12-09 17:12:01'),(56,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796814810343-844','Status -> DELIVERED','2026-12-09 17:12:13'),(57,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796796310017-402','Status -> DELIVERED','2026-12-09 17:12:19'),(58,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796582708247-498','Status -> DELIVERED','2026-12-09 17:12:22'),(59,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','4','Status -> APPROVED','2026-12-09 17:13:50'),(60,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','4','Status -> REFUNDED','2026-12-09 17:14:06'),(61,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','4','Status -> APPROVED','2026-12-09 17:14:10'),(62,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','4','Status -> REFUNDED','2026-12-09 17:14:12'),(63,1,'owner@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796814810343-844','Status -> DELIVERED','2026-12-09 17:25:07'),(64,1,'owner@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796814759398-321','Status -> DELIVERED','2026-12-09 17:25:13'),(65,1,'owner@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796811955307-387','Status -> DELIVERED','2026-12-09 17:25:17'),(66,1,'owner@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796798695608-953','Status -> DELIVERED','2026-12-09 17:25:19'),(67,1,'owner@vastraboutique.in','PROCESS_RETURN','ReturnRefund','5','Status -> APPROVED','2026-12-09 17:27:35'),(68,1,'owner@vastraboutique.in','PROCESS_RETURN','ReturnRefund','5','Status -> REFUNDED','2026-12-09 17:27:47'),(69,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796818609233-661','Status -> DELIVERED','2026-12-09 17:47:36'),(70,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796818801739-349','Status -> OUT_FOR_DELIVERY','2026-12-09 17:50:32'),(71,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796818801739-349','Status -> DELIVERED','2026-12-09 17:50:35'),(72,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','7','Status -> APPROVED','2026-12-09 17:51:50'),(73,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','7','Status -> APPROVED_REFUNDED_TO_SOURCE','2026-12-09 17:52:07'),(74,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','6','Status -> APPROVED','2026-12-09 17:52:24'),(75,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','6','Status -> APPROVED_REFUNDED_TO_STORE_CREDIT','2026-12-09 17:52:26'),(76,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796818801739-349','Status -> DELIVERED','2026-12-09 18:08:19'),(77,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796818609233-661','Status -> DELIVERED','2026-12-09 18:08:22'),(78,3,'orders@vastraboutique.in','UPDATE_ORDER_STATUS','Order','VAS-1796819952658-991','Status -> DELIVERED','2026-12-09 18:09:35'),(79,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','8','Status -> APPROVED','2026-12-09 18:10:15'),(80,3,'orders@vastraboutique.in','PROCESS_RETURN','ReturnRefund','8','Status -> APPROVED_REFUNDED_TO_SOURCE','2026-12-09 18:10:16'),(81,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','VAS-1796819952658-991','Status -> DELIVERED','2026-12-09 18:28:32'),(82,1,'owner@ahaancollection.com','UPDATE_CUSTOMER_STATUS','User','6','Status -> BLOCKED','2026-12-10 09:55:22'),(83,1,'owner@ahaancollection.com','UPDATE_CUSTOMER_STATUS','User','6','Status -> ACTIVE','2026-12-10 09:55:27'),(84,1,'owner@ahaancollection.com','UPDATE_SUPPORT_TICKET','SupportTicket','TKT-876846','RESOLVED','2026-12-10 10:01:14'),(85,3,'orders@ahaancollection.com','UPDATE_ORDER_STATUS','Order','VAS-1796878934912-264','Status -> DELIVERED','2026-12-10 10:55:40'),(86,3,'orders@ahaancollection.com','PROCESS_RETURN','ReturnRefund','9','Status -> APPROVED','2026-12-10 10:57:09'),(87,3,'orders@ahaancollection.com','PROCESS_RETURN','ReturnRefund','9','Status -> APPROVED_REFUNDED_TO_SOURCE','2026-12-10 10:57:19'),(88,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','VAS-1796881745968-486','Status -> DELIVERED','2026-12-10 11:19:43'),(89,3,'orders@ahaancollection.com','UPDATE_ORDER_STATUS','Order','VAS-1796881745968-486','Status -> RETURNED','2026-12-10 11:20:59'),(90,3,'orders@ahaancollection.com','PROCESS_RETURN','ReturnRefund','10','Status -> APPROVED_REFUNDED_TO_SOURCE','2026-12-10 11:21:16'),(91,1,'owner@ahaancollection.com','UPDATE_SUPPORT_TICKET','SupportTicket','TKT-876846','RESOLVED','2026-12-10 11:21:51'),(92,2,'catalogue@ahaancollection.com','SAVE_PRODUCT','Product','14','silk saree','2026-12-10 16:08:20'),(93,2,'catalogue@ahaancollection.com','SAVE_PRODUCT','Product','15','saree','2026-12-10 16:11:04'),(94,2,'catalogue@ahaancollection.com','SAVE_PRODUCT','Product','16','dress','2026-12-10 18:00:42'),(95,2,'catalogue@ahaancollection.com','SAVE_PRODUCT','Product','22','party dress','2026-12-10 18:11:57'),(96,5,'priya@ahaancollection.com','RAZORPAY_VERIFY_SUCCESS','Order','VAS-1797504280268-163','Payment ID: pay_dummy_1797504280406','2026-12-17 16:15:06'),(97,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','14','Festival collection','2026-12-17 17:24:46'),(98,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','14','Deleted CMS item','2026-12-17 17:25:34'),(99,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','15','Festival Sale','2026-12-17 17:27:00'),(100,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','15','Deleted CMS item','2026-12-17 17:29:56'),(101,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','16','festive1000','2026-12-17 17:30:48'),(102,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','16','Deleted CMS item','2026-12-17 17:31:37'),(103,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','18','FESTIVE SALE','2026-12-17 17:52:20'),(104,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','18','FESTIVE SALE','2026-12-17 17:54:47'),(105,1,'owner@ahaancollection.com','DELETE_PRODUCT_MEDIA','ProductMedia','3','Removed media','2026-12-17 22:55:30'),(106,1,'owner@ahaancollection.com','UPDATE_PRODUCT','Product','2','Varanasi Emerald Banarasi Brocade Saree','2026-12-17 22:55:43'),(107,1,'owner@ahaancollection.com','DELETE_PRODUCT','Product','14','Deleted product','2026-12-17 22:56:31'),(108,1,'owner@ahaancollection.com','SAVE_PRODUCT','Product','23','silk','2026-12-17 22:58:26'),(109,1,'owner@ahaancollection.com','SAVE_PRODUCT','Product','24','silk sareess','2026-12-17 23:40:09'),(110,1,'owner@ahaancollection.com','SAVE_PRODUCT','Product','25','silk saree','2026-12-17 23:40:37'),(111,1,'owner@ahaancollection.com','SAVE_PRODUCT','Product','26','silk sare','2026-12-17 23:41:15'),(112,1,'owner@ahaancollection.com','SAVE_PRODUCT','Product','27','silk sareee','2026-12-17 23:41:45'),(113,1,'owner@ahaancollection.com','SAVE_PRODUCT','Product','30','silk sareesss','2026-12-17 23:44:03'),(114,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','VAS-1796896438919-929','Status -> DELIVERED','2026-12-18 00:03:27'),(115,1,'owner@ahaancollection.com','SAVE_CATEGORY','Category','17','Kalankari','2026-12-18 00:04:52'),(116,1,'owner@ahaancollection.com','DELETE_CATEGORY','Category','17','Deleted category','2026-12-18 00:13:50'),(117,1,'owner@ahaancollection.com','DELETE_PRODUCT','Product','2','Archived ordered product Varanasi Emerald Banarasi Brocade Saree','2026-12-18 00:31:24'),(118,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','19','Bridal ware','2026-12-18 00:33:23'),(119,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','19','Deleted CMS item','2026-12-18 00:34:21'),(120,1,'owner@ahaancollection.com','SAVE_COUPON','Coupon','FESTIVE500','FLAT','2026-12-18 01:09:10'),(121,1,'owner@ahaancollection.com','TOGGLE_COUPON_DISPLAY','Coupon','3','FREESHIP display=true','2026-12-18 01:10:26'),(122,1,'owner@ahaancollection.com','DELETE_COUPON','Coupon','3','Deleted coupon','2026-12-18 01:17:05'),(123,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','20','New Collection','2026-12-18 01:25:08'),(124,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','21','Explore our new category ','2026-12-18 01:36:03'),(125,2,'catalogue@ahaancollection.com','UPDATE_VARIANT_STOCK','Variant','2','Stock -> 0','2026-12-18 10:15:21'),(126,2,'catalogue@ahaancollection.com','UPDATE_VARIANT_STOCK','Variant','5','Stock -> 0','2026-12-18 10:16:26'),(127,2,'catalogue@ahaancollection.com','UPDATE_VARIANT_STOCK','Variant','2','Stock -> 9','2026-12-18 10:16:53'),(128,2,'catalogue@ahaancollection.com','UPDATE_VARIANT_STOCK','Variant','5','Stock -> 9','2026-12-18 10:17:02'),(129,15,'kumar@gmail.com','RAZORPAY_VERIFY_SUCCESS','Order','AHN-1797577821520-246','Payment ID: pay_dummy_1797577821618','2026-12-18 12:40:24'),(130,3,'orders@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797577821520-246','Status -> PACKED','2026-12-18 12:45:57'),(131,3,'orders@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797577821520-246','Status -> SHIPPED','2026-12-18 12:46:31'),(132,3,'orders@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797577821520-246','Status -> OUT_FOR_DELIVERY','2026-12-18 12:46:42'),(133,3,'orders@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797577821520-246','Status -> DELIVERED','2026-12-18 12:46:56'),(134,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797577821520-246','Status -> PARTIALLY_RETURNED','2026-12-18 13:10:09'),(135,1,'owner@ahaancollection.com','PROCESS_RETURN','ReturnRefund','11','Status -> APPROVED_REFUNDED_TO_SOURCE','2026-12-18 13:10:34'),(136,15,'kumari@gmail.com','RAZORPAY_VERIFY_SUCCESS','Order','AHN-1797581799791-328','Payment ID: pay_dummy_1797581799884','2026-12-18 13:46:42'),(137,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797581799791-328','Status -> SHIPPED','2026-12-18 13:47:36'),(138,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797581799791-328','Status -> DELIVERED','2026-12-18 13:47:56'),(139,15,'kumari@gmail.com','RAZORPAY_VERIFY_SUCCESS','Order','AHN-1797581953828-529','Payment ID: pay_dummy_1797581953871','2026-12-18 13:49:15'),(140,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797581953828-529','Status -> DELIVERED','2026-12-18 13:49:43'),(141,15,'kumari@gmail.com','RAZORPAY_VERIFY_SUCCESS','Order','AHN-1797583460688-407','Payment ID: pay_dummy_1797583460733','2026-12-18 14:14:22'),(142,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797583460688-407','Status -> DELIVERED','2026-12-18 14:14:57'),(143,1,'owner@ahaancollection.com','PROCESS_RETURN','ReturnRefund','12','Status -> APPROVED','2026-12-18 14:16:04'),(144,1,'owner@ahaancollection.com','PROCESS_RETURN','ReturnRefund','12','Status -> APPROVED_REFUNDED_TO_SOURCE','2026-12-18 14:16:10'),(145,1,'owner@ahaancollection.com','PROCESS_RETURN','ReturnRefund','13','Status -> APPROVED','2026-12-18 14:16:52'),(146,1,'owner@ahaancollection.com','PROCESS_RETURN','ReturnRefund','13','Status -> APPROVED_REFUNDED_TO_SOURCE','2026-12-18 14:16:54'),(147,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','VAS-1797504280268-163','Status -> PACKED','2026-12-18 14:27:42'),(148,15,'kumari@gmail.com','RAZORPAY_VERIFY_SUCCESS','Order','AHN-1797588282979-728','Payment ID: pay_dummy_1797588283131','2026-12-18 15:34:47'),(149,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797588282979-728','Status -> DELIVERED','2026-12-18 15:35:14'),(150,15,'kumari@gmail.com','RAZORPAY_VERIFY_SUCCESS','Order','AHN-1797588377482-511','Payment ID: pay_dummy_1797588377611','2026-12-18 15:36:20'),(151,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797588377482-511','Status -> DELIVERED','2026-12-18 15:36:38'),(152,15,'kumari@gmail.com','RAZORPAY_VERIFY_SUCCESS','Order','AHN-1797588511602-745','Payment ID: pay_dummy_1797588511695','2026-12-18 15:38:35'),(153,15,'kumari@gmail.com','RAZORPAY_VERIFY_SUCCESS','Order','AHN-1797588583173-250','Payment ID: pay_dummy_1797588583286','2026-12-18 15:39:46'),(154,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797588583173-250','Status -> DELIVERED','2026-12-18 15:40:09'),(155,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797588511602-745','Status -> DELIVERED','2026-12-18 15:40:13'),(156,16,'swathy@gmail.com','RAZORPAY_VERIFY_SUCCESS','Order','AHN-1797590183217-320','Payment ID: pay_dummy_1797590183396','2026-12-18 16:06:27'),(157,1,'owner@ahaancollection.com','PROCESS_RETURN','ReturnRefund','15','Status -> APPROVED','2026-12-18 16:07:28'),(158,1,'owner@ahaancollection.com','PROCESS_RETURN','ReturnRefund','14','Status -> APPROVED','2026-12-18 16:07:32'),(159,1,'owner@ahaancollection.com','PROCESS_RETURN','ReturnRefund','14','Status -> APPROVED_REFUNDED_TO_SOURCE','2026-12-18 16:07:34'),(160,1,'owner@ahaancollection.com','PROCESS_RETURN','ReturnRefund','15','Status -> APPROVED_REFUNDED_TO_SOURCE','2026-12-18 16:07:36'),(161,1,'owner@ahaancollection.com','UPDATE_ORDER_STATUS','Order','AHN-1797590183217-320','Status -> DELIVERED','2026-12-18 16:07:47'),(162,1,'owner@ahaancollection.com','SAVE_CATEGORY','Category','18','Kalankari','2026-12-18 16:30:08'),(163,1,'owner@ahaancollection.com','DELETE_CATEGORY','Category','18','Deleted category','2026-12-18 16:30:49'),(164,1,'owner@ahaancollection.com','SAVE_CATEGORY','Category','19','kalankarii','2026-12-18 16:30:59'),(165,1,'owner@ahaancollection.com','DELETE_CATEGORY','Category','19','Deleted category','2026-12-18 16:31:15'),(166,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','22','custom sale','2026-12-18 17:32:32'),(167,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','22','Deleted CMS item','2026-12-18 17:33:02'),(168,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','23','festival sale','2026-12-18 17:38:25'),(169,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','23','Deleted CMS item','2026-12-18 17:39:06'),(170,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','24','festival sale','2026-12-18 17:39:33'),(171,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','24','Deleted CMS item','2026-12-18 17:40:02'),(172,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','25','big festival sale','2026-12-18 17:40:31'),(173,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','25','Deleted CMS item','2026-12-18 17:40:46'),(174,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','26','big festival sale','2026-12-18 17:42:48'),(175,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','26','big festival sale','2026-12-18 17:48:49'),(176,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','26','Deleted CMS item','2026-12-18 17:49:09'),(177,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','27','big sale tonight','2026-12-18 17:49:38'),(178,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','28','About Saree','2026-12-18 17:54:18'),(179,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','28','Deleted CMS item','2026-12-18 17:56:06'),(180,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','29','About saree','2026-12-18 17:56:43'),(181,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','29','About saree','2026-12-18 18:10:11'),(182,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','29','About sarees','2026-12-18 18:10:38'),(183,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','30','about dress','2026-12-18 18:11:40'),(184,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','30','Deleted CMS item','2026-12-18 18:11:59'),(185,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','29','Deleted CMS item','2026-12-18 18:12:16'),(186,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','31','Dress','2026-12-18 18:13:11'),(187,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','32','dress','2026-12-18 18:28:47'),(188,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','31','Deleted CMS item','2026-12-18 18:31:03'),(189,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','27','Deleted CMS item','2026-12-18 20:40:49'),(190,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','33','big sale starts','2026-12-18 20:41:35'),(191,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','34','western dress','2026-12-18 20:42:54'),(192,1,'owner@ahaancollection.com','SAVE_CMS','BannerPage','35','about dress','2026-12-18 20:43:49'),(193,1,'owner@ahaancollection.com','DELETE_CMS','BannerPage','35','Deleted CMS item','2026-12-18 20:44:05');
/*!40000 ALTER TABLE `audit_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `banner_pages`
--

DROP TABLE IF EXISTS `banner_pages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `banner_pages` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL,
  `slug` varchar(180) DEFAULT NULL,
  `content` text,
  `image_url` varchar(500) DEFAULT NULL,
  `link_url` varchar(500) DEFAULT NULL,
  `placement` varchar(40) NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'PUBLISHED',
  `sort_order` int NOT NULL DEFAULT '0',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `theme_color` varchar(32) DEFAULT '#5e1322',
  `badge_text` varchar(120) DEFAULT NULL,
  `image_only` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `slug` (`slug`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `banner_pages`
--

LOCK TABLES `banner_pages` WRITE;
/*!40000 ALTER TABLE `banner_pages` DISABLE KEYS */;
INSERT INTO `banner_pages` VALUES (1,'Free Fall & Pico + Express Shipping on Orders Above Rs. 1,999 | Use Code WELCOME10','announcement-top','Free shipping above Rs. 1,999',NULL,'/shop','ANNOUNCEMENT','PUBLISHED',1,'2026-12-04 21:32:38','#5e1322',NULL,0,'2026-12-18 20:32:22'),(2,'Handwoven Bridal Kanjeevarams & Banarasis','hero-bridal','Discover heirloom pure silk weaves crafted by master artisans.','/images/banners/hero-bridal.jpg','/shop?collection=wedding','HERO_SLIDER','PUBLISHED',1,'2026-12-17 18:00:52','#5e1322','FESTIVE & BRIDAL 2026',0,'2026-12-18 20:32:22'),(3,'Festive Couture Dresses & Anarkalis','hero-dresses','Contemporary silhouettes tailored with traditional zardozi and chikankari.','/images/banners/hero-dresses.jpg','/shop?category=dresses','HERO_SLIDER','PUBLISHED',2,'2026-12-17 18:00:52','#5e1322','HERITAGE SILK EDIT',0,'2026-12-18 20:32:22'),(4,'About Ahaan Collection','about','Ahaan Collection Heritage Sarees & Dresses celebrates India\'s living textile traditions while offering contemporary silhouettes and custom tailoring.',NULL,NULL,'STATIC_PAGE','PUBLISHED',1,'2026-12-09 18:25:45','#5e1322',NULL,0,'2026-12-18 20:32:22'),(5,'Shipping Policy','shipping-policy','Orders are dispatched within 24-48 hours. Custom-stitched orders require 5-7 additional business days. Free shipping applies on orders above Rs. 1,999.',NULL,NULL,'STATIC_PAGE','PUBLISHED',2,'2026-12-04 21:32:38','#5e1322',NULL,0,'2026-12-18 20:32:22'),(6,'Return & Exchange Policy','return-policy','Ahaan Collection offers a 7-day return window from the date of delivery for unused items with original tags and packaging intact. Custom-stitched blouses/dresses, fall & pico altered sarees, and final-sale items are non-returnable. Once the returned item passes quality inspection, refunds are initiated to the original payment method (or store credit) within 5 working days.',NULL,NULL,'STATIC_PAGE','PUBLISHED',3,'2026-12-09 18:25:45','#5e1322',NULL,0,'2026-12-18 20:32:22'),(7,'Privacy Policy','privacy-policy','We respect your privacy and comply with applicable data protection laws. You may request access or deletion/anonymization of your personal data at any time from your profile.',NULL,NULL,'STATIC_PAGE','PUBLISHED',4,'2026-12-04 21:32:38','#5e1322',NULL,0,'2026-12-18 20:32:22'),(8,'Terms & Conditions','terms','All prices shown on Ahaan Collection are inclusive of applicable GST. Payment processing is handled via PCI DSS compliant gateways.',NULL,NULL,'STATIC_PAGE','PUBLISHED',5,'2026-12-09 18:25:45','#5e1322',NULL,0,'2026-12-18 20:32:22'),(9,'Frequently Asked Questions','faq','Q: Are blouse pieces included with sarees? A: Most heritage sarees include an unstitched 0.8m blouse piece; check the product specification table.',NULL,NULL,'STATIC_PAGE','PUBLISHED',6,'2026-12-04 21:32:38','#5e1322',NULL,0,'2026-12-18 20:32:22'),(10,'How to Care for Pure Kanjeevaram & Banarasi Silks','blog-silk-care','Pure mulberry silk and real zari weaves deserve gentle care: always dry clean, refold every 3 months along different creases, and wrap in breathable unbleached muslin.','/images/banners/journal-silk-care.jpg',NULL,'BLOG','PUBLISHED',1,'2026-12-09 18:42:41','#5e1322',NULL,0,'2026-12-18 20:32:22'),(13,'Free  Shipping on Orders Above Rs. 999 | Use Code WELCOME5','free-shipping-on-orders-above-rs-999-use-code-welcome5','free shipping','','/shop','ANNOUNCEMENT','PUBLISHED',0,'2026-12-09 16:35:23','#5e1322',NULL,0,'2026-12-18 20:32:22'),(17,'Pure Mulberry Silk Crafted on Traditional Looms','hero-handloom-weave','Each weave is hand-finished with complimentary fall & pico on orders above ₹1,999.','/images/banners/hero-handloom-weave.jpg','/shop?category=kanjeevaram-sarees','HERO_SLIDER','PUBLISHED',3,'2026-12-17 18:00:52','#5e1322','ARTISAN LOOMS',0,'2026-12-18 20:32:22'),(18,'FESTIVE SALE','festive-sale-1797510139756','FESTIVAL SALE I S ON','http://localhost:8080/uploads/cms/163f440b-b57.webp','/shop','HERO_SLIDER','PUBLISHED',4,'2026-12-17 17:54:47','#ff66b0',NULL,0,'2026-12-18 20:32:22'),(20,'New Collection','new-collection-1797537307534','Check our new collection','http://localhost:8080/uploads/cms/b8490384-f49.jfif','/shop','HERO_SLIDER','PUBLISHED',5,'2026-12-18 01:25:08','#5e1322','New collection',0,'2026-12-18 20:32:22'),(21,'Explore our new category ','explore-our-new-category-1797537962389','Explore our new category of dress','http://localhost:8080/uploads/cms/035e2f8c-799.webp','/shop','HERO_SLIDER','PUBLISHED',6,'2026-12-18 01:36:02','#5e1322','New category',0,'2026-12-18 20:32:22'),(32,'dress','dress-1797598727215','A dress or fashion blog is a space dedicated to outfit ideas, styling guides, fabric notes, and seasonal trends—whether you want to read one for inspiration or start your own.','/uploads/cms/123a46cc-d45.jpg','/shop','BLOG','PUBLISHED',3,'2026-12-18 18:28:47','#5e1322',NULL,0,'2026-12-18 20:32:22'),(33,'big sale starts','big-sale-starts-1797606695058','','/uploads/cms/fcc6f92e-882.avif','','HERO_SLIDER','PUBLISHED',7,'2026-12-18 20:41:35','#5e1322',NULL,1,'2026-12-18 20:41:35'),(34,'western dress','western','A dress or fashion blog is a space dedicated to outfit ideas, styling guides, fabric notes, and seasonal trends—whether you want to read one for inspiration or start your own.','/uploads/cms/06f704b9-fe9.webp','/shop','BLOG','PUBLISHED',4,'2026-12-18 20:42:54','#5e1322',NULL,0,'2026-12-18 20:42:54');
/*!40000 ALTER TABLE `banner_pages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cart_items`
--

DROP TABLE IF EXISTS `cart_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cart_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `quantity` int NOT NULL DEFAULT '1',
  `unit_price_snapshot` decimal(10,2) NOT NULL,
  `fall_pico_selected` tinyint(1) NOT NULL DEFAULT '0',
  `petticoat_selected` tinyint(1) NOT NULL DEFAULT '0',
  `custom_stitching_selected` tinyint(1) NOT NULL DEFAULT '0',
  `stitching_notes` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_cart_item_cart` (`cart_id`),
  KEY `fk_cart_item_variant` (`variant_id`),
  CONSTRAINT `fk_cart_item_cart` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_cart_item_variant` FOREIGN KEY (`variant_id`) REFERENCES `variants` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=78 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_items`
--

LOCK TABLES `cart_items` WRITE;
/*!40000 ALTER TABLE `cart_items` DISABLE KEYS */;
INSERT INTO `cart_items` VALUES (13,22,19,2,999.00,0,0,0,''),(40,38,1,1,14999.00,0,0,0,''),(42,3,11,1,1399.00,0,0,0,NULL),(43,3,4,2,2499.00,0,0,0,NULL),(44,3,16,1,2799.00,0,0,0,NULL),(45,3,7,1,6499.00,0,0,0,NULL),(46,3,5,1,5999.00,0,0,0,NULL),(48,3,4,1,2499.00,0,0,0,NULL),(49,3,1,1,14999.00,0,0,0,NULL),(50,38,18,2,8499.00,0,0,0,NULL),(77,71,7,1,6499.00,0,0,0,NULL);
/*!40000 ALTER TABLE `cart_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `carts`
--

DROP TABLE IF EXISTS `carts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `carts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `session_id` varchar(120) DEFAULT NULL,
  `coupon_code` varchar(40) DEFAULT NULL,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_cart_user` (`user_id`),
  KEY `idx_cart_session` (`session_id`),
  CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=75 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `carts`
--

LOCK TABLES `carts` WRITE;
/*!40000 ALTER TABLE `carts` DISABLE KEYS */;
INSERT INTO `carts` VALUES (1,NULL,'sess_sd5fcpsur81796399999495',NULL,'2026-12-04 21:33:15'),(3,5,NULL,NULL,'2026-12-18 02:04:02'),(4,7,NULL,NULL,'2026-12-04 22:08:26'),(5,8,NULL,NULL,'2026-12-09 17:46:06'),(9,NULL,'sess_0ykqn7qx3s1796399986399',NULL,'2026-12-06 00:25:38'),(11,NULL,'sess_f184epocg41796619065880',NULL,'2026-12-07 10:21:07'),(12,NULL,'sess_4j9epf06no1796619180573',NULL,'2026-12-07 10:23:01'),(13,NULL,'sess_j3o6hykro1796638516000',NULL,'2026-12-07 15:45:16'),(14,NULL,'sess_u9fxgj95pb1796789329093',NULL,'2026-12-09 09:38:50'),(15,NULL,'sess_rfccgam4ua1796789641965',NULL,'2026-12-09 09:44:02'),(16,NULL,'sess_thc3rprqap1796790602800',NULL,'2026-12-09 10:00:04'),(17,NULL,'sess_qwsy4d1e111796793083156',NULL,'2026-12-09 10:41:24'),(18,NULL,'sess_oet3csiz371796793225736',NULL,'2026-12-09 10:43:47'),(19,NULL,'sess_32n9io5ufr1796794002091',NULL,'2026-12-09 10:56:43'),(20,NULL,'sess_2pz0xsm4jg1796794790996',NULL,'2026-12-09 11:09:52'),(21,NULL,'sess_9pdm28hwki1796799058835',NULL,'2026-12-09 12:21:04'),(22,9,NULL,NULL,'2026-12-09 12:25:37'),(24,NULL,'sess_grdrw76rg21796498052615',NULL,'2026-12-09 17:19:44'),(25,NULL,'sess_49eau4pm0l1796817270196',NULL,'2026-12-09 17:24:30'),(26,NULL,'sess_umvxwnt51o1796818490115',NULL,'2026-12-09 17:44:50'),(27,NULL,'sess_6mew83w0cy1796819159258',NULL,'2026-12-09 17:56:00'),(28,NULL,'sess_5lj4lrtdk81796820767065',NULL,'2026-12-09 18:22:48'),(29,NULL,'sess_075dcakejd1796820987431',NULL,'2026-12-09 18:26:27'),(30,NULL,'sess_83lp72n9yk1796821008645',NULL,'2026-12-09 18:26:49'),(32,NULL,'sess_kst3av9fpj1796878788722',NULL,'2026-12-10 10:29:49'),(33,10,NULL,NULL,'2026-12-10 11:25:12'),(34,11,NULL,NULL,'2026-12-10 11:25:34'),(35,NULL,'sess_f9d0lpoy061796882655215',NULL,'2026-12-10 11:34:15'),(36,NULL,'sess_kqlujhtut41796883016501',NULL,'2026-12-10 11:40:17'),(37,NULL,'sess_pjain0q5m31796883748024',NULL,'2026-12-10 11:52:29'),(38,NULL,'sess_ok54k9p3j21796883918867',NULL,'2026-12-10 11:53:49'),(39,NULL,'sess_ghu86vtjrg1796883892244',NULL,'2026-12-10 11:54:53'),(40,NULL,'sess_jpcbk456sm1796889263013',NULL,'2026-12-10 13:24:23'),(41,NULL,'sess_t6khyjchak1796889748885',NULL,'2026-12-10 13:32:29'),(45,12,NULL,NULL,'2026-12-10 15:14:33'),(46,NULL,'sess_zka9mdf5ai1796875827291',NULL,'2026-12-10 15:15:21'),(47,NULL,'sess_6g1kg84g051796897731829',NULL,'2026-12-10 15:45:32'),(48,NULL,'sess_afrxu2jb1v1797504530379',NULL,'2026-12-17 16:18:50'),(49,NULL,'sess_khi5tidbfb1797507353655',NULL,'2026-12-17 17:05:54'),(50,NULL,'sess_gpg3o97cbi1797508333992',NULL,'2026-12-17 17:22:14'),(51,NULL,'sess_jte9q4piui1797509375632',NULL,'2026-12-17 17:39:36'),(52,NULL,'sess_aplsozp5px1797509386020',NULL,'2026-12-17 17:39:46'),(53,NULL,'sess_8knflypv6f1797510055027',NULL,'2026-12-17 17:50:55'),(54,NULL,'sess_ukao4hfoo91797510149480',NULL,'2026-12-17 17:52:30'),(56,NULL,'sess_0mtcwy01sr1797510774113',NULL,'2026-12-17 18:02:54'),(58,NULL,'sess_lrnolv8db81797528261428',NULL,'2026-12-17 22:54:22'),(60,NULL,'sess_l2nw003awt1797526797170',NULL,'2026-12-18 02:04:27'),(61,NULL,'sess_jk4jymfogz1797568269493',NULL,'2026-12-18 10:01:11'),(62,13,NULL,NULL,'2026-12-18 10:15:02'),(63,14,NULL,NULL,'2026-12-18 10:16:27'),(64,NULL,'sess_9ymlv0s0351797572695595',NULL,'2026-12-18 11:14:56'),(65,NULL,'sess_runywvymil1797572846474',NULL,'2026-12-18 11:17:29'),(66,NULL,'sess_0gfez51bqc1797573100059',NULL,'2026-12-18 11:21:42'),(67,NULL,'sess_h4jfcqx68a1797577624501',NULL,'2026-12-18 12:37:05'),(68,15,NULL,NULL,'2026-12-18 15:39:46'),(69,NULL,'sess_4t2jvo18ow1797578061265',NULL,'2026-12-18 12:44:21'),(70,NULL,'sess_uv1xobgq6d1797583222907',NULL,'2026-12-18 14:10:23'),(71,16,NULL,'FESTIVE500','2026-12-18 16:21:09'),(72,17,NULL,NULL,'2026-12-18 18:15:21'),(73,NULL,'sess_0xnvemeubs1797606586692',NULL,'2026-12-18 20:39:47'),(74,NULL,'sess_exy1h025281797606594341',NULL,'2026-12-18 20:39:55');
/*!40000 ALTER TABLE `carts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(120) NOT NULL,
  `parent_id` bigint DEFAULT NULL,
  `slug` varchar(150) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `image_url` varchar(500) DEFAULT NULL,
  `return_window_days` int NOT NULL DEFAULT '7',
  `seo_title` varchar(180) DEFAULT NULL,
  `seo_description` varchar(320) DEFAULT NULL,
  `sort_order` int NOT NULL DEFAULT '0',
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `slug` (`slug`),
  KEY `fk_category_parent` (`parent_id`),
  CONSTRAINT `fk_category_parent` FOREIGN KEY (`parent_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (1,'Sarees',NULL,'sarees','Handwoven and designer sarees across India','/images/categories/cat-sarees.jpg',7,'Buy Heritage & Designer Sarees Online | Ahaan Collection','Explore Banarasi, Kanjeevaram, Silk, Cotton & Designer Sarees.',1,1,'2026-12-04 21:32:38'),(2,'Dresses',NULL,'dresses','Contemporary ethnic, party, casual and festive dresses','/images/categories/cat-dresses.jpg',10,'Buy Ethnic & Western Dresses Online | Ahaan Collection','Shop Kurtis, Gowns, Party, Casual & Ethnic Dresses.',2,1,'2026-12-04 21:32:38'),(3,'Silk Sarees',1,'silk-sarees','Pure mulberry and tussar silk sarees',NULL,7,NULL,NULL,1,1,'2026-12-04 21:32:38'),(4,'Cotton Sarees',1,'cotton-sarees','Breathable handloom cotton sarees',NULL,7,NULL,NULL,2,1,'2026-12-04 21:32:38'),(5,'Georgette Sarees',1,'georgette-sarees','Flowy georgette drapes for every occasion',NULL,7,NULL,NULL,3,1,'2026-12-04 21:32:38'),(6,'Chiffon Sarees',1,'chiffon-sarees','Lightweight chiffon sarees',NULL,7,NULL,NULL,4,1,'2026-12-04 21:32:38'),(7,'Banarasi Sarees',1,'banarasi-sarees','Authentic Varanasi zari brocade sarees',NULL,5,NULL,NULL,5,1,'2026-12-04 21:32:38'),(8,'Kanjeevaram Sarees',1,'kanjeevaram-sarees','Bridal Kanchipuram silk sarees',NULL,5,NULL,NULL,6,1,'2026-12-04 21:32:38'),(9,'Designer Sarees',1,'designer-sarees','Modern embroidered and cocktail sarees',NULL,7,NULL,NULL,7,1,'2026-12-04 21:32:38'),(10,'Casual Dresses',2,'casual-dresses','Everyday comfort silhouettes',NULL,10,NULL,NULL,1,1,'2026-12-04 21:32:38'),(11,'Party Dresses',2,'party-dresses','Statement evening and cocktail dresses',NULL,10,NULL,NULL,2,1,'2026-12-04 21:32:38'),(12,'Ethnic Dresses',2,'ethnic-dresses','Anarkalis, festive maxis and Indo-western sets',NULL,10,NULL,NULL,3,1,'2026-12-04 21:32:38'),(13,'Western Dresses',2,'western-dresses','Chic midi, wrap and A-line dresses',NULL,10,NULL,NULL,4,1,'2026-12-04 21:32:38'),(14,'Kurtis',2,'kurtis','Handblock, chikankari and daily kurtis',NULL,10,NULL,NULL,5,1,'2026-12-04 21:32:38'),(15,'Gowns',2,'gowns','Floor-length embroidered and reception gowns',NULL,7,NULL,NULL,6,1,'2026-12-04 21:32:38');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `collections`
--

DROP TABLE IF EXISTS `collections`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `collections` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(120) NOT NULL,
  `slug` varchar(140) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `banner_image_url` varchar(500) DEFAULT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `sort_order` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `slug` (`slug`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `collections`
--

LOCK TABLES `collections` WRITE;
/*!40000 ALTER TABLE `collections` DISABLE KEYS */;
INSERT INTO `collections` VALUES (1,'New Arrivals','new-arrivals','Fresh weaves and silhouettes added this week',NULL,1,1),(2,'Best Sellers','best-sellers','Most loved sarees and dresses by our patrons',NULL,1,2),(3,'Wedding','wedding','Bridal Kanjeevarams, Banarasis and reception gowns',NULL,1,3),(4,'Festive','festive','Celebratory zari, gota patti and jewel-toned drapes',NULL,1,4),(5,'Sale','sale','Seasonal archive & special value offers',NULL,1,5);
/*!40000 ALTER TABLE `collections` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `coupons`
--

DROP TABLE IF EXISTS `coupons`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `coupons` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(40) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `discount_type` varchar(30) NOT NULL,
  `discount_value` decimal(10,2) NOT NULL,
  `max_discount_amount` decimal(10,2) DEFAULT NULL,
  `min_order_value` decimal(10,2) NOT NULL DEFAULT '0.00',
  `buy_x_qty` int DEFAULT NULL,
  `get_y_qty` int DEFAULT NULL,
  `stackable` tinyint(1) NOT NULL DEFAULT '0',
  `usage_limit` int DEFAULT NULL,
  `used_count` int NOT NULL DEFAULT '0',
  `valid_from` datetime NOT NULL,
  `valid_until` datetime NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `display_on_storefront` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `coupons`
--

LOCK TABLES `coupons` WRITE;
/*!40000 ALTER TABLE `coupons` DISABLE KEYS */;
INSERT INTO `coupons` VALUES (1,'WELCOME10','10% off on your first Ahaan Collection order (up to Rs. 1500)','PERCENTAGE',10.00,1500.00,1999.00,NULL,NULL,0,500,8,'2026-01-01 00:00:00','2027-12-31 23:59:59',1,0),(2,'FESTIVE500','Flat Rs. 500 off on orders above Rs. 4999','FLAT',500.00,NULL,4999.00,NULL,NULL,0,300,1,'2026-01-01 00:00:00','2027-12-31 23:59:59',1,1),(4,'WELCOME5',NULL,'PERCENTAGE',5.00,NULL,1000.00,NULL,NULL,0,1000,3,'2026-01-01 00:00:00','2027-12-31 23:59:59',1,0),(5,'HAPPY40','Flat 40% off sitewide','PERCENTAGE',40.00,NULL,0.00,NULL,NULL,0,1000,1,'2026-01-01 00:00:00','2027-12-31 23:59:59',1,1),(6,'BIGBOGO','Buy 1 Get 1 Free sitewide','BUY_X_GET_Y',0.00,NULL,0.00,1,1,0,1000,4,'2026-01-01 00:00:00','2027-12-31 23:59:59',1,1);
/*!40000 ALTER TABLE `coupons` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int NOT NULL,
  `version` varchar(50) DEFAULT NULL,
  `description` varchar(200) NOT NULL,
  `type` varchar(20) NOT NULL,
  `script` varchar(1000) NOT NULL,
  `checksum` int DEFAULT NULL,
  `installed_by` varchar(100) NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `flyway_schema_history_s_idx` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `flyway_schema_history`
--

LOCK TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history` VALUES (1,'1','init schema','SQL','V1__init_schema.sql',-1868856374,'root','2026-12-04 16:02:38',2243,1),(2,'2','seed data','SQL','V2__seed_data.sql',-1210476165,'root','2026-12-04 16:02:38',84,1),(3,'3','fix seed passwords','SQL','V3__fix_seed_passwords.sql',1074665237,'root','2026-12-04 16:08:20',25,1),(4,'4','default 5 percent gst','SQL','V4__default_5_percent_gst.sql',967897470,'root','2026-12-05 19:37:18',54,1),(5,'5','order delivered at','SQL','V5__order_delivered_at.sql',-2142412754,'root','2026-12-06 12:58:29',237,1),(6,'6','refinements','SQL','V6__refinements.sql',752104140,'root','2026-12-09 09:13:04',497,1),(7,'7','return status workflow','SQL','V7__return_status_workflow.sql',151734293,'root','2026-12-09 12:13:20',301,1),(8,'8','rename to ahaan collection','SQL','V8__rename_to_ahaan_collection.sql',-1194144828,'root','2026-12-09 12:55:45',71,1),(9,'9','unique images','SQL','V9__unique_images.sql',978685234,'root','2026-12-09 13:12:41',95,1),(10,'10','seed third hero slide','SQL','V10__seed_third_hero_slide.sql',121802910,'root','2026-12-17 12:08:57',18,1),(11,'11','banner theme color','SQL','V11__banner_theme_color.sql',-1263793697,'root','2026-12-17 12:20:27',162,1),(12,'12','banner badge text','SQL','V12__banner_badge_text.sql',-962853847,'root','2026-12-17 12:30:52',93,1),(13,'13','coupon display flag','SQL','V13__coupon_display_flag.sql',-1421604393,'root','2026-12-17 19:37:20',275,1),(14,'14','seed showcase coupons','SQL','V14__seed_showcase_coupons.sql',-1416213177,'root','2026-12-17 19:45:47',44,1),(15,'15','item level returns','SQL','V15__item_level_returns.sql',116539335,'root','2026-12-18 07:38:20',218,1),(16,'16','return coupon deduction','SQL','V16__return_coupon_deduction.sql',761781646,'root','2026-12-18 08:11:57',170,1),(17,'17','delayed loyalty points','SQL','V17__delayed_loyalty_points.sql',-711009370,'root','2026-12-18 08:11:57',113,1),(18,'18','cleanup admin customer records','SQL','V18__cleanup_admin_customer_records.sql',1003177224,'root','2026-12-18 08:11:57',17,1),(19,'19','bogo free item','SQL','V19__bogo_free_item.sql',434863873,'root','2026-12-18 10:00:26',395,1),(20,'20','banner image only','SQL','V20__banner_image_only.sql',1563046500,'root','2026-12-18 12:17:31',328,1),(21,'21','banner created at','SQL','V21__banner_created_at.sql',932470553,'root','2026-12-18 15:02:23',289,1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `loyalty_accounts`
--

DROP TABLE IF EXISTS `loyalty_accounts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `loyalty_accounts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `points_balance` int NOT NULL DEFAULT '0',
  `store_credit_balance` decimal(10,2) NOT NULL DEFAULT '0.00',
  `referral_code` varchar(30) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  UNIQUE KEY `referral_code` (`referral_code`),
  CONSTRAINT `fk_loyalty_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `loyalty_accounts`
--

LOCK TABLES `loyalty_accounts` WRITE;
/*!40000 ALTER TABLE `loyalty_accounts` DISABLE KEYS */;
INSERT INTO `loyalty_accounts` VALUES (1,5,760,13148.00,'PRIYA250'),(2,1,0,0.00,'VAS1'),(3,6,100,0.00,'VAS6B87E'),(4,7,100,0.00,'VAS74406'),(5,8,55,11499.00,'VAS8F54F'),(6,2,0,0.00,'VAS2'),(7,3,0,0.00,'VAS3'),(8,9,100,0.00,'VAS99A27'),(9,4,0,0.00,'VAS4'),(10,10,100,0.00,'VAS10854C'),(11,11,100,0.00,'VAS11C272'),(12,12,100,0.00,'VAS1220A4'),(13,13,100,0.00,'VAS13DDE3'),(14,14,100,0.00,'VAS1484F5'),(15,15,122,0.00,'VAS154527'),(16,16,100,0.00,'VAS162AF1'),(17,17,100,0.00,'VAS17A724');
/*!40000 ALTER TABLE `loyalty_accounts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `loyalty_transactions`
--

DROP TABLE IF EXISTS `loyalty_transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `loyalty_transactions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `loyalty_account_id` bigint NOT NULL,
  `points_delta` int NOT NULL DEFAULT '0',
  `credit_delta` decimal(10,2) NOT NULL DEFAULT '0.00',
  `description` varchar(255) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_lt_account` (`loyalty_account_id`),
  CONSTRAINT `fk_lt_account` FOREIGN KEY (`loyalty_account_id`) REFERENCES `loyalty_accounts` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `loyalty_transactions`
--

LOCK TABLES `loyalty_transactions` WRITE;
/*!40000 ALTER TABLE `loyalty_transactions` DISABLE KEYS */;
INSERT INTO `loyalty_transactions` VALUES (1,5,-164,0.00,'Redeemed on order VAS-1796811955307-387','2026-12-09 15:55:55'),(2,5,87,0.00,'Earned 1 pt per Rs. 100 spent on order VAS-1796811955307-387','2026-12-09 15:56:01'),(3,5,-87,0.00,'Redeemed on order VAS-1796812067341-782','2026-12-09 15:57:47'),(4,5,134,0.00,'Earned 1 pt per Rs. 100 spent on order VAS-1796812067341-782','2026-12-09 15:57:49'),(5,5,-134,0.00,'Redeemed on order VAS-1796812260400-889','2026-12-09 16:01:00'),(6,5,94,0.00,'Earned 1 pt per Rs. 100 spent on order VAS-1796814759398-321','2026-12-09 16:42:44'),(7,5,-94,0.00,'Redeemed on order VAS-1796814810343-844','2026-12-09 16:43:30'),(8,5,21,0.00,'Earned 1 pt per Rs. 100 spent on order VAS-1796814810343-844','2026-12-09 16:43:36'),(9,5,24,0.00,'Earned 1 pt per Rs. 100 spent on order VAS-1796818801739-349','2026-12-09 17:50:06'),(10,5,10,0.00,'Earned 1 pt per Rs. 100 spent on order VAS-1796819952658-991','2026-12-09 18:09:17'),(11,1,5,0.00,'Earned 1 pt per Rs. 100 spent on order VAS-1796878934912-264','2026-12-10 10:32:19'),(12,1,10,0.00,'Earned 1 pt per Rs. 100 spent on order VAS-1796881745968-486','2026-12-10 11:19:09'),(13,1,149,0.00,'Earned 1 pt per Rs. 100 spent on order VAS-1796896617358-278','2026-12-10 15:28:16'),(14,1,99,0.00,'Earned 1 pt per Rs. 100 spent on order VAS-1797504280268-163','2026-12-17 16:15:06'),(15,15,61,0.00,'Earned 1 pt per Rs. 100 spent on order AHN-1797577821520-246','2026-12-18 12:40:24'),(16,15,-39,0.00,'Reversed 39 pts for returned item (party dress) on order AHN-1797577821520-246','2026-12-18 13:10:34');
/*!40000 ALTER TABLE `loyalty_transactions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notification_logs`
--

DROP TABLE IF EXISTS `notification_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `recipient` varchar(160) NOT NULL,
  `channel` varchar(20) NOT NULL,
  `template_type` varchar(60) NOT NULL,
  `subject` varchar(200) DEFAULT NULL,
  `body` text,
  `status` varchar(20) NOT NULL DEFAULT 'SENT',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=188 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notification_logs`
--

LOCK TABLES `notification_logs` WRITE;
/*!40000 ALTER TABLE `notification_logs` DISABLE KEYS */;
INSERT INTO `notification_logs` VALUES (1,5,'priya@example.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796401143517-822','Thank you for shopping with Vastra! Order VAS-1796401143517-822 for Rs. 14999.00 is confirmed. Est. delivery: 2026-12-06','SENT','2026-12-04 21:49:12'),(2,5,'9845011111','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796401143517-822 for Rs. 14999.00 is confirmed. Est. delivery: 2026-12-06','SENT','2026-12-04 21:49:12'),(3,5,'9845011111','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796401143517-822 for Rs. 14999.00 is confirmed. Est. delivery: 2026-12-06','SENT','2026-12-04 21:49:12'),(4,6,'pavan@gmail.com','EMAIL','REGISTRATION_VERIFY','Verify your Vastra account','Welcome to Vastra! Your verification OTP is: 980295','SENT','2026-12-04 22:07:22'),(5,NULL,'9493927139','SMS','OTP_LOGIN',NULL,'Your Vastra OTP is 596432. Valid for 10 minutes.','SENT','2026-12-04 22:07:58'),(6,NULL,'9493927139','SMS','OTP_LOGIN',NULL,'Your Vastra OTP is 726127. Valid for 10 minutes.','SENT','2026-12-04 22:08:14'),(7,8,'pavan1@gmail.com','EMAIL','REGISTRATION_VERIFY','Verify your Vastra account','Welcome to Vastra! Your verification OTP is: 608241','SENT','2026-12-04 22:09:17'),(8,5,'priya@example.com','EMAIL','ORDER_SHIPPED','Order VAS-1796401143517-822 Update: SHIPPED','Your Vastra order VAS-1796401143517-822 is now SHIPPED.','SENT','2026-12-04 22:24:22'),(9,8,'pavan1@gmail.com','EMAIL','ORDER_SHIPPED','Order VAS-1796403027208-612 Update: SHIPPED','Your Vastra order VAS-1796403027208-612 is now SHIPPED.','SENT','2026-12-04 22:24:26'),(10,NULL,'jnbhv@bjhn.jh','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796498188959-569','Thank you for shopping with Vastra! Order VAS-1796498188959-569 for Rs. 1098.00 is confirmed. Est. delivery: 2026-12-08','SENT','2026-12-06 00:46:32'),(11,NULL,'9009090900','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796498188959-569 for Rs. 1098.00 is confirmed. Est. delivery: 2026-12-08','SENT','2026-12-06 00:46:32'),(12,NULL,'9009090900','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796498188959-569 for Rs. 1098.00 is confirmed. Est. delivery: 2026-12-08','SENT','2026-12-06 00:46:32'),(13,5,'priya@example.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796560347418-877','Thank you for shopping with Vastra! Order VAS-1796560347418-877 for Rs. 2499.00 is confirmed. Est. delivery: 2026-12-10','SENT','2026-12-06 18:02:29'),(14,5,'9900990099','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796560347418-877 for Rs. 2499.00 is confirmed. Est. delivery: 2026-12-10','SENT','2026-12-06 18:02:29'),(15,5,'9900990099','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796560347418-877 for Rs. 2499.00 is confirmed. Est. delivery: 2026-12-10','SENT','2026-12-06 18:02:29'),(16,5,'priya@example.com','EMAIL','ORDER_CANCELLED','Order VAS-1796560347418-877 Cancelled','Your order VAS-1796560347418-877 has been cancelled. Any prepaid amount will be refunded.','SENT','2026-12-06 18:02:39'),(17,5,'priya@example.com','EMAIL','ORDER_DELIVERED','Order VAS-1796401143517-822 Update: DELIVERED','Your Vastra order VAS-1796401143517-822 is now DELIVERED.','SENT','2026-12-06 18:18:51'),(18,5,'priya@example.com','EMAIL','ABANDONED_CART','Items are waiting in your Vastra bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-06 19:00:00'),(19,5,'priya@example.com','EMAIL','ABANDONED_CART','Items are waiting in your Vastra bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-07 00:00:00'),(20,NULL,'care@vastraboutique.in','EMAIL','LOW_STOCK_ALERT','Low Stock Alert: VAS-ANA-CHM-S','SKU VAS-ANA-CHM-S has only 3 units left.','SENT','2026-12-07 00:15:15'),(21,5,'priya@example.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796582708247-498','Thank you for shopping with Vastra! Order VAS-1796582708247-498 for Rs. 7498.00 is confirmed. Est. delivery: 2026-12-11','SENT','2026-12-07 00:15:15'),(22,5,'9900990099','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796582708247-498 for Rs. 7498.00 is confirmed. Est. delivery: 2026-12-11','SENT','2026-12-07 00:15:15'),(23,5,'9900990099','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796582708247-498 for Rs. 7498.00 is confirmed. Est. delivery: 2026-12-11','SENT','2026-12-07 00:15:15'),(24,5,'priya@example.com','EMAIL','ORDER_DELIVERED','Order VAS-1796582708247-498 Update: DELIVERED','Your Vastra order VAS-1796582708247-498 is now DELIVERED.','SENT','2026-12-07 00:15:55'),(25,8,'pavan1@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796796310017-402','Thank you for shopping with Vastra! Order VAS-1796796310017-402 for Rs. 6499.00 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 11:35:36'),(26,8,'9090909090','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796796310017-402 for Rs. 6499.00 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 11:35:36'),(27,8,'9090909090','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796796310017-402 for Rs. 6499.00 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 11:35:36'),(28,8,'pavan1@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796798835041-439','Thank you for shopping with Vastra! Order VAS-1796798835041-439 for Rs. 5448.10 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 12:17:15'),(29,8,'9090909000','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796798835041-439 for Rs. 5448.10 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 12:17:15'),(30,8,'9090909000','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796798835041-439 for Rs. 5448.10 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 12:17:15'),(31,9,'govardhankosuri@gmail.com','EMAIL','REGISTRATION_VERIFY','Verify your Vastra account','Welcome to Vastra! Your verification OTP is: 739019','SENT','2026-12-09 12:22:47'),(32,NULL,'9652368186','SMS','OTP_LOGIN',NULL,'Your Vastra OTP is 625756. Valid for 10 minutes.','SENT','2026-12-09 12:25:15'),(33,8,'pavan1@gmail.com','EMAIL','SUPPORT_TICKET','Ticket Received: TKT-876846','Thank you for contacting Vastra Care. Your ticket TKT-876846 is open.','SENT','2026-12-09 12:34:37'),(34,5,'priya@example.com','EMAIL','ABANDONED_CART','Items are waiting in your Vastra bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-09 13:59:59'),(35,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796403027208-612 Update: DELIVERED','Your Vastra order VAS-1796403027208-612 is now DELIVERED.','SENT','2026-12-09 14:51:36'),(36,8,'pavan1@gmail.com','EMAIL','ORDER_CANCELLED','Order VAS-1796807780700-780 Cancelled','Your order VAS-1796807780700-780 has been cancelled. Any prepaid amount will be refunded.','SENT','2026-12-09 14:54:24'),(37,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796798695608-953 Update: DELIVERED','Your Vastra order VAS-1796798695608-953 is now DELIVERED.','SENT','2026-12-09 14:55:58'),(38,5,'priya@example.com','EMAIL','ABANDONED_CART','Items are waiting in your Vastra bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-09 15:00:00'),(39,NULL,'care@vastraboutique.in','EMAIL','LOW_STOCK_ALERT','Low Stock Alert: VAS-DES-RUB-FS','SKU VAS-DES-RUB-FS has only 4 units left.','SENT','2026-12-09 15:56:01'),(40,8,'pavan1@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796811955307-387','Thank you for shopping with Vastra! Order VAS-1796811955307-387 for Rs. 8783.10 is confirmed. Est. delivery: 2026-12-19','SENT','2026-12-09 15:56:01'),(41,8,'9009090900','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796811955307-387 for Rs. 8783.10 is confirmed. Est. delivery: 2026-12-19','SENT','2026-12-09 15:56:01'),(42,8,'9009090900','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796811955307-387 for Rs. 8783.10 is confirmed. Est. delivery: 2026-12-19','SENT','2026-12-09 15:56:01'),(43,8,'pavan1@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796812067341-782','Thank you for shopping with Vastra! Order VAS-1796812067341-782 for Rs. 13412.10 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 15:57:49'),(44,8,'9009090900','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796812067341-782 for Rs. 13412.10 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 15:57:50'),(45,8,'9009090900','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796812067341-782 for Rs. 13412.10 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 15:57:50'),(46,5,'priya@example.com','EMAIL','ABANDONED_CART','Items are waiting in your Vastra bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-09 16:00:00'),(47,NULL,'care@vastraboutique.in','EMAIL','LOW_STOCK_ALERT','Low Stock Alert: VAS-GWN-WIN-S','SKU VAS-GWN-WIN-S has only 1 units left.','SENT','2026-12-09 16:42:43'),(48,8,'pavan1@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796814759398-321','Thank you for shopping with Vastra! Order VAS-1796814759398-321 for Rs. 9499.05 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 16:42:44'),(49,8,'9009090900','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796814759398-321 for Rs. 9499.05 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 16:42:44'),(50,8,'9009090900','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796814759398-321 for Rs. 9499.05 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 16:42:44'),(51,8,'pavan1@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796814810343-844','Thank you for shopping with Vastra! Order VAS-1796814810343-844 for Rs. 2155.10 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 16:43:36'),(52,8,'9009090900','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796814810343-844 for Rs. 2155.10 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 16:43:36'),(53,8,'9009090900','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796814810343-844 for Rs. 2155.10 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 16:43:36'),(54,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796814810343-844 Update: DELIVERED','Your Vastra order VAS-1796814810343-844 is now DELIVERED.','SENT','2026-12-09 16:57:57'),(55,5,'priya@example.com','EMAIL','ABANDONED_CART','Items are waiting in your Vastra bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-09 17:00:00'),(56,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796798835041-439 Update: DELIVERED','Your Vastra order VAS-1796798835041-439 is now DELIVERED.','SENT','2026-12-09 17:12:01'),(57,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796814810343-844 Update: DELIVERED','Your Vastra order VAS-1796814810343-844 is now DELIVERED.','SENT','2026-12-09 17:12:13'),(58,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796796310017-402 Update: DELIVERED','Your Vastra order VAS-1796796310017-402 is now DELIVERED.','SENT','2026-12-09 17:12:19'),(59,5,'priya@example.com','EMAIL','ORDER_DELIVERED','Order VAS-1796582708247-498 Update: DELIVERED','Your Vastra order VAS-1796582708247-498 is now DELIVERED.','SENT','2026-12-09 17:12:22'),(60,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796814810343-844 Update: DELIVERED','Your Vastra order VAS-1796814810343-844 is now DELIVERED.','SENT','2026-12-09 17:25:07'),(61,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796814759398-321 Update: DELIVERED','Your Vastra order VAS-1796814759398-321 is now DELIVERED.','SENT','2026-12-09 17:25:13'),(62,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796811955307-387 Update: DELIVERED','Your Vastra order VAS-1796811955307-387 is now DELIVERED.','SENT','2026-12-09 17:25:17'),(63,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796798695608-953 Update: DELIVERED','Your Vastra order VAS-1796798695608-953 is now DELIVERED.','SENT','2026-12-09 17:25:19'),(64,NULL,'care@vastraboutique.in','EMAIL','LOW_STOCK_ALERT','Low Stock Alert: VAS-BAN-EMR-FS','SKU VAS-BAN-EMR-FS has only 5 units left.','SENT','2026-12-09 17:46:49'),(65,8,'pavan1@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796818609233-661','Thank you for shopping with Vastra! Order VAS-1796818609233-661 for Rs. 11548.00 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 17:46:49'),(66,8,'9090909090','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796818609233-661 for Rs. 11548.00 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 17:46:49'),(67,8,'9090909090','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796818609233-661 for Rs. 11548.00 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 17:46:49'),(68,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796818609233-661 Update: DELIVERED','Your Vastra order VAS-1796818609233-661 is now DELIVERED.','SENT','2026-12-09 17:47:36'),(69,8,'pavan1@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796818801739-349','Thank you for shopping with Vastra! Order VAS-1796818801739-349 for Rs. 2499.00 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 17:50:06'),(70,8,'9090909090','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796818801739-349 for Rs. 2499.00 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 17:50:06'),(71,8,'9090909090','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796818801739-349 for Rs. 2499.00 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 17:50:06'),(72,8,'pavan1@gmail.com','EMAIL','ORDER_OUT_FOR_DELIVERY','Order VAS-1796818801739-349 Update: OUT_FOR_DELIVERY','Your Vastra order VAS-1796818801739-349 is now OUT_FOR_DELIVERY.','SENT','2026-12-09 17:50:32'),(73,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796818801739-349 Update: DELIVERED','Your Vastra order VAS-1796818801739-349 is now DELIVERED.','SENT','2026-12-09 17:50:35'),(74,5,'priya@example.com','EMAIL','ABANDONED_CART','Items are waiting in your Vastra bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-09 18:00:00'),(75,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796818801739-349 Update: DELIVERED','Your Vastra order VAS-1796818801739-349 is now DELIVERED.','SENT','2026-12-09 18:08:19'),(76,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796818609233-661 Update: DELIVERED','Your Vastra order VAS-1796818609233-661 is now DELIVERED.','SENT','2026-12-09 18:08:22'),(77,8,'pavan1@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796819952658-991','Thank you for shopping with Vastra! Order VAS-1796819952658-991 for Rs. 1098.00 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 18:09:17'),(78,8,'9090909090','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796819952658-991 for Rs. 1098.00 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 18:09:17'),(79,8,'9090909090','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Vastra! Order VAS-1796819952658-991 for Rs. 1098.00 is confirmed. Est. delivery: 2026-12-13','SENT','2026-12-09 18:09:17'),(80,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796819952658-991 Update: DELIVERED','Your Vastra order VAS-1796819952658-991 is now DELIVERED.','SENT','2026-12-09 18:09:35'),(81,8,'pavan1@gmail.com','EMAIL','ORDER_DELIVERED','Order VAS-1796819952658-991 Update: DELIVERED','Your Ahaan Collection order VAS-1796819952658-991 is now DELIVERED.','SENT','2026-12-09 18:28:32'),(82,5,'priya@ahaancollection.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-10 10:00:00'),(83,5,'priya@ahaancollection.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796878934912-264','Thank you for shopping with Ahaan Collection! Order VAS-1796878934912-264 for Rs. 598.00 is confirmed. Est. delivery: 2026-12-14','SENT','2026-12-10 10:32:19'),(84,5,'9900990099','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order VAS-1796878934912-264 for Rs. 598.00 is confirmed. Est. delivery: 2026-12-14','SENT','2026-12-10 10:32:19'),(85,5,'9900990099','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order VAS-1796878934912-264 for Rs. 598.00 is confirmed. Est. delivery: 2026-12-14','SENT','2026-12-10 10:32:19'),(86,5,'priya@ahaancollection.com','EMAIL','ORDER_DELIVERED','Order VAS-1796878934912-264 Update: DELIVERED','Your Ahaan Collection order VAS-1796878934912-264 is now DELIVERED.','SENT','2026-12-10 10:55:40'),(87,5,'priya@ahaancollection.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796881745968-486','Thank you for shopping with Ahaan Collection! Order VAS-1796881745968-486 for Rs. 1098.00 is confirmed. Est. delivery: 2026-12-14','SENT','2026-12-10 11:19:09'),(88,5,'9900990099','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order VAS-1796881745968-486 for Rs. 1098.00 is confirmed. Est. delivery: 2026-12-14','SENT','2026-12-10 11:19:09'),(89,5,'9900990099','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order VAS-1796881745968-486 for Rs. 1098.00 is confirmed. Est. delivery: 2026-12-14','SENT','2026-12-10 11:19:09'),(90,5,'priya@ahaancollection.com','EMAIL','ORDER_DELIVERED','Order VAS-1796881745968-486 Update: DELIVERED','Your Ahaan Collection order VAS-1796881745968-486 is now DELIVERED.','SENT','2026-12-10 11:19:43'),(91,5,'priya@ahaancollection.com','EMAIL','ORDER_RETURNED','Order VAS-1796881745968-486 Update: RETURNED','Your Ahaan Collection order VAS-1796881745968-486 is now RETURNED.','SENT','2026-12-10 11:20:59'),(92,10,'kumar@gm.com','EMAIL','REGISTRATION_VERIFY','Verify your Ahaan Collection account','Welcome to Ahaan Collection! Your verification OTP is: 972321','SENT','2026-12-10 11:25:03'),(93,5,'priya@ahaancollection.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-10 12:00:00'),(94,5,'priya@ahaancollection.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-10 13:00:00'),(95,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-10 13:00:00'),(96,5,'priya@ahaancollection.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-10 14:00:00'),(97,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-10 14:00:00'),(98,5,'priya@ahaancollection.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-10 15:00:00'),(99,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-10 15:00:00'),(100,NULL,'9090909091','SMS','OTP_LOGIN',NULL,'Your Ahaan Collection OTP is 669617. Valid for 10 minutes.','SENT','2026-12-10 15:13:34'),(101,5,'priya@ahaancollection.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796896438919-929','Thank you for shopping with Ahaan Collection! Order VAS-1796896438919-929 for Rs. 1547.00 is confirmed. Est. delivery: 2026-12-14','SENT','2026-12-10 15:23:59'),(102,5,'9900990099','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order VAS-1796896438919-929 for Rs. 1547.00 is confirmed. Est. delivery: 2026-12-14','SENT','2026-12-10 15:23:59'),(103,5,'9900990099','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order VAS-1796896438919-929 for Rs. 1547.00 is confirmed. Est. delivery: 2026-12-14','SENT','2026-12-10 15:23:59'),(104,5,'priya@ahaancollection.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1796896617358-278','Thank you for shopping with Ahaan Collection! Order VAS-1796896617358-278 for Rs. 14999.00 is confirmed. Est. delivery: 2026-12-14','SENT','2026-12-10 15:28:16'),(105,5,'9900990099','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order VAS-1796896617358-278 for Rs. 14999.00 is confirmed. Est. delivery: 2026-12-14','SENT','2026-12-10 15:28:16'),(106,5,'9900990099','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order VAS-1796896617358-278 for Rs. 14999.00 is confirmed. Est. delivery: 2026-12-14','SENT','2026-12-10 15:28:16'),(107,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-10 16:00:00'),(108,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-10 17:00:00'),(109,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-10 18:00:00'),(110,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-17 15:00:00'),(111,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-17 16:00:00'),(112,NULL,'care@ahaancollection.com','EMAIL','LOW_STOCK_ALERT','Low Stock Alert: VAS-GWN-WIN-S','SKU VAS-GWN-WIN-S has only 1 units left.','SENT','2026-12-17 16:15:06'),(113,5,'priya@ahaancollection.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: VAS-1797504280268-163','Thank you for shopping with Ahaan Collection! Order VAS-1797504280268-163 for Rs. 9999.00 is confirmed. Est. delivery: 2026-12-21','SENT','2026-12-17 16:15:06'),(114,5,'9900990099','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order VAS-1797504280268-163 for Rs. 9999.00 is confirmed. Est. delivery: 2026-12-21','SENT','2026-12-17 16:15:06'),(115,5,'9900990099','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order VAS-1797504280268-163 for Rs. 9999.00 is confirmed. Est. delivery: 2026-12-21','SENT','2026-12-17 16:15:06'),(116,5,'priya@ahaancollection.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-17 17:00:00'),(117,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-17 17:00:00'),(118,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-17 18:00:00'),(119,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-17 23:00:00'),(120,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 00:00:00'),(121,5,'priya@ahaancollection.com','EMAIL','ORDER_DELIVERED','Order VAS-1796896438919-929 Update: DELIVERED','Your Ahaan Collection order VAS-1796896438919-929 is now DELIVERED.','SENT','2026-12-18 00:03:28'),(122,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 01:00:00'),(123,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 02:00:00'),(124,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 10:00:00'),(125,NULL,'9090909091','SMS','OTP_LOGIN',NULL,'Your Ahaan Collection OTP is 370971. Valid for 10 minutes.','SENT','2026-12-18 10:13:50'),(126,NULL,'8989898989','SMS','OTP_LOGIN',NULL,'Your Ahaan Collection OTP is 060891. Valid for 10 minutes.','SENT','2026-12-18 10:14:53'),(127,NULL,'9493927139','SMS','OTP_LOGIN',NULL,'Your Ahaan Collection OTP is 546044. Valid for 10 minutes.','SENT','2026-12-18 10:15:38'),(128,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 11:00:00'),(129,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 12:00:00'),(130,NULL,'9090909090','SMS','OTP_LOGIN',NULL,'Your Ahaan Collection OTP is 253838. Valid for 10 minutes.','SENT','2026-12-18 12:08:36'),(131,NULL,'7897897899','SMS','OTP_LOGIN',NULL,'Your Ahaan Collection OTP is 205655. Valid for 10 minutes.','SENT','2026-12-18 12:08:52'),(132,NULL,'7897897898','SMS','OTP_LOGIN',NULL,'Your Ahaan Collection OTP is 910726. Valid for 10 minutes.','SENT','2026-12-18 12:09:22'),(133,NULL,'7897897899','SMS','OTP_LOGIN',NULL,'Your Ahaan Collection OTP is 465755. Valid for 10 minutes.','SENT','2026-12-18 12:13:04'),(134,15,'kumar@gmail.com','EMAIL','REGISTRATION_VERIFY','Verify your Ahaan Collection account','Welcome to Ahaan Collection! Your verification OTP is: 224621','SENT','2026-12-18 12:37:33'),(135,15,'kumar@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: AHN-1797577821520-246','Thank you for shopping with Ahaan Collection! Order AHN-1797577821520-246 for Rs. 6117.30 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 12:40:24'),(136,15,'9090919191','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797577821520-246 for Rs. 6117.30 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 12:40:24'),(137,15,'9090919191','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797577821520-246 for Rs. 6117.30 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 12:40:24'),(138,15,'kumar@gmail.com','EMAIL','ORDER_PACKED','Order AHN-1797577821520-246 Update: PACKED','Your Ahaan Collection order AHN-1797577821520-246 is now PACKED.','SENT','2026-12-18 12:45:57'),(139,15,'kumar@gmail.com','EMAIL','ORDER_SHIPPED','Order AHN-1797577821520-246 Update: SHIPPED','Your Ahaan Collection order AHN-1797577821520-246 is now SHIPPED.','SENT','2026-12-18 12:46:31'),(140,15,'kumar@gmail.com','EMAIL','ORDER_OUT_FOR_DELIVERY','Order AHN-1797577821520-246 Update: OUT_FOR_DELIVERY','Your Ahaan Collection order AHN-1797577821520-246 is now OUT_FOR_DELIVERY.','SENT','2026-12-18 12:46:42'),(141,15,'kumar@gmail.com','EMAIL','ORDER_DELIVERED','Order AHN-1797577821520-246 Update: DELIVERED','Your Ahaan Collection order AHN-1797577821520-246 is now DELIVERED.','SENT','2026-12-18 12:46:56'),(142,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 13:00:00'),(143,15,'kumar@gmail.com','EMAIL','ORDER_PARTIALLY_RETURNED','Order AHN-1797577821520-246 Update: PARTIALLY_RETURNED','Your Ahaan Collection order AHN-1797577821520-246 is now PARTIALLY_RETURNED.','SENT','2026-12-18 13:10:09'),(144,NULL,'care@ahaancollection.com','EMAIL','LOW_STOCK_ALERT','Low Stock Alert: VAS-DES-RUB-FS','SKU VAS-DES-RUB-FS has only 3 units left.','SENT','2026-12-18 13:46:42'),(145,15,'kumari@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: AHN-1797581799791-328','Thank you for shopping with Ahaan Collection! Order AHN-1797581799791-328 for Rs. 8499.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 13:46:42'),(146,15,'9090909191','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797581799791-328 for Rs. 8499.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 13:46:42'),(147,15,'9090909191','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797581799791-328 for Rs. 8499.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 13:46:42'),(148,15,'kumari@gmail.com','EMAIL','ORDER_SHIPPED','Order AHN-1797581799791-328 Update: SHIPPED','Your Ahaan Collection order AHN-1797581799791-328 is now SHIPPED.','SENT','2026-12-18 13:47:36'),(149,15,'kumari@gmail.com','EMAIL','ORDER_DELIVERED','Order AHN-1797581799791-328 Update: DELIVERED','Your Ahaan Collection order AHN-1797581799791-328 is now DELIVERED.','SENT','2026-12-18 13:47:56'),(150,15,'kumari@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: AHN-1797581953828-529','Thank you for shopping with Ahaan Collection! Order AHN-1797581953828-529 for Rs. 2499.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 13:49:15'),(151,15,'9090909191','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797581953828-529 for Rs. 2499.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 13:49:15'),(152,15,'9090909191','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797581953828-529 for Rs. 2499.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 13:49:15'),(153,15,'kumari@gmail.com','EMAIL','ORDER_DELIVERED','Order AHN-1797581953828-529 Update: DELIVERED','Your Ahaan Collection order AHN-1797581953828-529 is now DELIVERED.','SENT','2026-12-18 13:49:43'),(154,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 14:00:00'),(155,15,'kumari@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: AHN-1797583460688-407','Thank you for shopping with Ahaan Collection! Order AHN-1797583460688-407 for Rs. 17897.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 14:14:22'),(156,15,'9090909191','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797583460688-407 for Rs. 17897.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 14:14:22'),(157,15,'9090909191','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797583460688-407 for Rs. 17897.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 14:14:22'),(158,15,'kumari@gmail.com','EMAIL','ORDER_DELIVERED','Order AHN-1797583460688-407 Update: DELIVERED','Your Ahaan Collection order AHN-1797583460688-407 is now DELIVERED.','SENT','2026-12-18 14:14:57'),(159,5,'priya@ahaancollection.com','EMAIL','ORDER_PACKED','Order VAS-1797504280268-163 Update: PACKED','Your Ahaan Collection order VAS-1797504280268-163 is now PACKED.','SENT','2026-12-18 14:27:42'),(160,16,'swathy@gmail.com','EMAIL','REGISTRATION_VERIFY','Verify your Ahaan Collection account','Welcome to Ahaan Collection! Your verification OTP is: 807307','SENT','2026-12-18 14:46:24'),(161,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 15:00:00'),(162,15,'kumari@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: AHN-1797588282979-728','Thank you for shopping with Ahaan Collection! Order AHN-1797588282979-728 for Rs. 1598.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 15:34:47'),(163,15,'9090909191','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797588282979-728 for Rs. 1598.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 15:34:47'),(164,15,'9090909191','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797588282979-728 for Rs. 1598.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 15:34:47'),(165,15,'kumari@gmail.com','EMAIL','ORDER_DELIVERED','Order AHN-1797588282979-728 Update: DELIVERED','Your Ahaan Collection order AHN-1797588282979-728 is now DELIVERED.','SENT','2026-12-18 15:35:14'),(166,15,'kumari@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: AHN-1797588377482-511','Thank you for shopping with Ahaan Collection! Order AHN-1797588377482-511 for Rs. 4697.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 15:36:20'),(167,15,'9090909191','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797588377482-511 for Rs. 4697.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 15:36:20'),(168,15,'9090909191','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797588377482-511 for Rs. 4697.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 15:36:20'),(169,15,'kumari@gmail.com','EMAIL','ORDER_DELIVERED','Order AHN-1797588377482-511 Update: DELIVERED','Your Ahaan Collection order AHN-1797588377482-511 is now DELIVERED.','SENT','2026-12-18 15:36:38'),(170,15,'kumari@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: AHN-1797588511602-745','Thank you for shopping with Ahaan Collection! Order AHN-1797588511602-745 for Rs. 2077.80 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 15:38:35'),(171,15,'9090909191','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797588511602-745 for Rs. 2077.80 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 15:38:35'),(172,15,'9090909191','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797588511602-745 for Rs. 2077.80 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 15:38:35'),(173,NULL,'care@ahaancollection.com','EMAIL','LOW_STOCK_ALERT','Low Stock Alert: VAS-505515','SKU VAS-505515 has only 5 units left.','SENT','2026-12-18 15:39:46'),(174,15,'kumari@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: AHN-1797588583173-250','Thank you for shopping with Ahaan Collection! Order AHN-1797588583173-250 for Rs. 5896.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 15:39:46'),(175,15,'9090909191','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797588583173-250 for Rs. 5896.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 15:39:46'),(176,15,'9090909191','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797588583173-250 for Rs. 5896.00 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 15:39:46'),(177,15,'kumari@gmail.com','EMAIL','ORDER_DELIVERED','Order AHN-1797588583173-250 Update: DELIVERED','Your Ahaan Collection order AHN-1797588583173-250 is now DELIVERED.','SENT','2026-12-18 15:40:09'),(178,15,'kumari@gmail.com','EMAIL','ORDER_DELIVERED','Order AHN-1797588511602-745 Update: DELIVERED','Your Ahaan Collection order AHN-1797588511602-745 is now DELIVERED.','SENT','2026-12-18 15:40:13'),(179,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 16:00:00'),(180,16,'swathy@gmail.com','EMAIL','ORDER_CONFIRMED','Order Confirmed: AHN-1797590183217-320','Thank you for shopping with Ahaan Collection! Order AHN-1797590183217-320 for Rs. 2607.30 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 16:06:27'),(181,16,'9900990099','SMS','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797590183217-320 for Rs. 2607.30 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 16:06:27'),(182,16,'9900990099','WHATSAPP','ORDER_CONFIRMED',NULL,'Thank you for shopping with Ahaan Collection! Order AHN-1797590183217-320 for Rs. 2607.30 is confirmed. Est. delivery: 2026-12-22','SENT','2026-12-18 16:06:27'),(183,16,'swathy@gmail.com','EMAIL','ORDER_DELIVERED','Order AHN-1797590183217-320 Update: DELIVERED','Your Ahaan Collection order AHN-1797590183217-320 is now DELIVERED.','SENT','2026-12-18 16:07:47'),(184,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 17:00:00'),(185,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 18:00:00'),(186,17,'rakhi@gmail.com','EMAIL','REGISTRATION_VERIFY','Verify your Ahaan Collection account','Welcome to Ahaan Collection! Your verification OTP is: 683080','SENT','2026-12-18 18:15:09'),(187,9,'govardhankosuri@gmail.com','EMAIL','ABANDONED_CART','Items are waiting in your Ahaan Collection bag','Complete your order before your handpicked sarees and dresses sell out.','SENT','2026-12-18 21:00:00');
/*!40000 ALTER TABLE `notification_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_items`
--

DROP TABLE IF EXISTS `order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `variant_id` bigint NOT NULL,
  `product_name` varchar(200) NOT NULL,
  `sku` varchar(80) NOT NULL,
  `size` varchar(30) NOT NULL,
  `colour` varchar(60) NOT NULL,
  `quantity` int NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `tax_amount` decimal(10,2) NOT NULL,
  `fall_pico_selected` tinyint(1) NOT NULL DEFAULT '0',
  `petticoat_selected` tinyint(1) NOT NULL DEFAULT '0',
  `custom_stitching_selected` tinyint(1) NOT NULL DEFAULT '0',
  `stitching_notes` varchar(500) DEFAULT NULL,
  `returnable` tinyint(1) NOT NULL DEFAULT '1',
  `bogo_free` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `fk_oi_order` (`order_id`),
  KEY `fk_oi_variant` (`variant_id`),
  CONSTRAINT `fk_oi_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_oi_variant` FOREIGN KEY (`variant_id`) REFERENCES `variants` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=51 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_items`
--

LOCK TABLES `order_items` WRITE;
/*!40000 ALTER TABLE `order_items` DISABLE KEYS */;
INSERT INTO `order_items` VALUES (1,1,1,'Royal Crimson Kanjeevaram Silk Saree','VAS-KAN-RED-FS','FREE_SIZE','Crimson Red',1,14999.00,714.24,0,0,0,'',1,0),(2,2,18,'Ruby Red Silk Designer Pre-Draped Saree','VAS-DES-RUB-FS','FREE_SIZE','Ruby Red',1,8499.00,404.71,0,0,0,'',1,0),(3,3,19,'jeanss','VAS-826726','FREE_SIZE','blue',1,999.00,47.57,0,0,0,'',1,0),(4,4,4,'Jaipur Ivory Cotton Mulmul Saree','VAS-COT-IVR-FS','FREE_SIZE','Ivory Indigo',1,2499.00,119.00,0,0,0,'',1,0),(5,5,19,'jeanss','VAS-826726','FREE_SIZE','blue',1,999.00,47.57,0,0,0,'',1,0),(6,5,7,'Zardozi Champagne Anarkali Ethnic Dress','VAS-ANA-CHM-S','S','Champagne Gold',1,6499.00,309.48,0,0,0,'',1,0),(7,6,7,'Zardozi Champagne Anarkali Ethnic Dress','VAS-ANA-CHM-S','S','Champagne Gold',1,6499.00,309.48,0,0,0,'',1,0),(8,7,5,'Blush Rose Sequin Georgette Saree','VAS-GEO-BLS-FS','FREE_SIZE','Blush Rose',1,5999.00,285.67,0,0,0,'',1,0),(9,8,5,'Blush Rose Sequin Georgette Saree','VAS-GEO-BLS-FS','FREE_SIZE','Blush Rose',1,5999.00,285.67,0,0,0,'',1,0),(10,9,11,'Indigo Handblock Cotton Kurti','VAS-KUR-IND-S','S','Indigo',1,1399.00,66.62,0,0,0,'',1,0),(11,10,18,'Ruby Red Silk Designer Pre-Draped Saree','VAS-DES-RUB-FS','FREE_SIZE','Ruby Red',1,8499.00,404.71,0,1,1,'Bust: 36\", Waist: 30\", Hip: 38\", Length: 14.5\", Sleeve: 9\"',0,0),(12,11,1,'Royal Crimson Kanjeevaram Silk Saree','VAS-KAN-RED-FS','FREE_SIZE','Crimson Red',1,14999.00,714.24,0,0,0,'',1,0),(13,12,18,'Ruby Red Silk Designer Pre-Draped Saree','VAS-DES-RUB-FS','FREE_SIZE','Ruby Red',1,8499.00,404.71,0,0,0,'',1,0),(14,13,14,'Velvet Wine Evening Reception Gown','VAS-GWN-WIN-S','S','Wine',1,9999.00,476.14,0,0,0,'',1,0),(15,14,14,'Velvet Wine Evening Reception Gown','VAS-GWN-WIN-S','S','Wine',1,9999.00,476.14,0,0,0,'',1,0),(16,15,4,'Jaipur Ivory Cotton Mulmul Saree','VAS-COT-IVR-FS','FREE_SIZE','Ivory Indigo',1,2499.00,119.00,0,0,0,'',1,0),(17,16,11,'Indigo Handblock Cotton Kurti','VAS-KUR-IND-S','S','Indigo',1,1399.00,66.62,0,0,0,'',1,0),(18,17,3,'Varanasi Emerald Banarasi Brocade Saree','VAS-BAN-EMR-FS','FREE_SIZE','Emerald Green',1,11499.00,547.57,0,0,0,'',1,0),(19,18,4,'Jaipur Ivory Cotton Mulmul Saree','VAS-COT-IVR-FS','FREE_SIZE','Ivory Indigo',1,2499.00,119.00,0,0,0,'',1,0),(20,19,19,'jeanss','VAS-826726','FREE_SIZE','blue',1,999.00,47.57,0,0,0,'',1,0),(21,20,21,'t shirt','VAS-599583','FREE_SIZE','Classic',1,499.00,23.76,0,0,0,'',1,0),(22,21,19,'jeanss','VAS-826726','FREE_SIZE','blue',1,999.00,47.57,0,0,0,'',1,0),(23,22,11,'Indigo Handblock Cotton Kurti','VAS-KUR-IND-S','S','Indigo',1,1399.00,66.62,0,0,0,'',1,0),(24,23,1,'Royal Crimson Kanjeevaram Silk Saree','VAS-KAN-RED-FS','FREE_SIZE','Crimson Red',1,14999.00,714.24,0,0,0,'',1,0),(25,24,14,'Velvet Wine Evening Reception Gown','VAS-GWN-WIN-S','S','Wine',1,9999.00,476.14,0,0,0,NULL,1,0),(26,25,26,'silk','VAS-505515','FREE_SIZE','Classic',1,1399.00,66.62,0,0,0,NULL,1,0),(27,25,11,'Indigo Handblock Cotton Kurti','VAS-KUR-IND-S','S','Indigo',1,1399.00,66.62,0,0,0,NULL,1,0),(28,25,25,'party dress','VAS-517328','FREE_SIZE','Classic',1,3999.00,190.43,0,0,0,NULL,1,0),(29,26,18,'Ruby Red Silk Designer Pre-Draped Saree','VAS-DES-RUB-FS','FREE_SIZE','Ruby Red',1,8499.00,404.71,0,0,0,NULL,1,0),(30,26,4,'Jaipur Ivory Cotton Mulmul Saree','VAS-COT-IVR-FS','FREE_SIZE','Ivory Indigo',1,2499.00,119.00,0,0,0,NULL,1,0),(31,27,4,'Jaipur Ivory Cotton Mulmul Saree','VAS-COT-IVR-FS','FREE_SIZE','Ivory Indigo',2,2499.00,238.00,0,0,0,NULL,1,0),(32,28,1,'Royal Crimson Kanjeevaram Silk Saree','VAS-KAN-RED-FS','FREE_SIZE','Crimson Red',1,14999.00,714.24,0,0,0,NULL,1,0),(33,28,26,'silk','VAS-505515','FREE_SIZE','Classic',1,1399.00,66.62,0,0,0,NULL,1,0),(34,28,27,'silk sareess','VAS-009008','FREE_SIZE','Classic',1,1499.00,71.38,0,0,0,NULL,1,0),(35,29,26,'silk','VAS-505515','FREE_SIZE','Classic',1,1399.00,66.62,0,0,0,NULL,0,1),(36,29,27,'silk sareess','VAS-009008','FREE_SIZE','Classic',1,1499.00,71.38,0,0,0,NULL,0,0),(37,30,26,'silk','VAS-505515','FREE_SIZE','Classic',1,1399.00,66.62,0,0,0,NULL,0,1),(38,30,27,'silk sareess','VAS-009008','FREE_SIZE','Classic',1,1499.00,71.38,0,0,0,NULL,0,0),(39,31,30,'silk sareee','VAS-105290','FREE_SIZE','Classic',1,1399.00,66.62,0,0,0,NULL,1,0),(40,31,29,'silk sare','VAS-074837','FREE_SIZE','Classic',1,1599.00,76.14,0,0,0,NULL,1,0),(41,31,28,'silk saree','VAS-037281','FREE_SIZE','Classic',1,1699.00,80.90,0,0,0,NULL,1,0),(42,32,30,'silk sareee','VAS-105290','FREE_SIZE','Classic',1,1399.00,66.62,0,0,0,NULL,1,0),(43,32,31,'silk sareesss','VAS-242533','FREE_SIZE','Classic',1,1899.00,90.43,0,0,0,NULL,1,0),(44,33,26,'silk','VAS-505515','FREE_SIZE','Classic',1,1399.00,66.62,0,0,0,NULL,1,0),(45,33,27,'silk sareess','VAS-009008','FREE_SIZE','Classic',1,1499.00,71.38,0,0,0,NULL,1,0),(46,33,31,'silk sareesss','VAS-242533','FREE_SIZE','Classic',1,1899.00,90.43,0,0,0,NULL,1,0),(47,33,29,'silk sare','VAS-074837','FREE_SIZE','Classic',1,1599.00,76.14,0,0,0,NULL,1,0),(48,34,21,'t shirt','VAS-599583','FREE_SIZE','Classic',1,499.00,23.76,0,0,0,NULL,1,0),(49,34,19,'jeanss','VAS-826726','FREE_SIZE','blue',1,999.00,47.57,0,0,0,NULL,1,0),(50,34,11,'Indigo Handblock Cotton Kurti','VAS-KUR-IND-S','S','Indigo',1,1399.00,66.62,0,0,0,NULL,1,0);
/*!40000 ALTER TABLE `order_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_number` varchar(40) NOT NULL,
  `user_id` bigint DEFAULT NULL,
  `guest_email` varchar(160) DEFAULT NULL,
  `guest_phone` varchar(20) DEFAULT NULL,
  `shipping_address_json` text NOT NULL,
  `billing_address_json` text NOT NULL,
  `delivery_preference` varchar(40) NOT NULL DEFAULT 'STANDARD',
  `gift_wrap` tinyint(1) NOT NULL DEFAULT '0',
  `gift_message` varchar(300) DEFAULT NULL,
  `status` varchar(40) NOT NULL DEFAULT 'PLACED',
  `payment_status` varchar(30) NOT NULL DEFAULT 'PENDING',
  `payment_method` varchar(30) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  `discount_amount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `shipping_fee` decimal(10,2) NOT NULL DEFAULT '0.00',
  `cod_fee` decimal(10,2) NOT NULL DEFAULT '0.00',
  `addon_fee` decimal(10,2) NOT NULL DEFAULT '0.00',
  `gst_amount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `total_amount` decimal(10,2) NOT NULL,
  `coupon_code` varchar(40) DEFAULT NULL,
  `idempotency_key` varchar(120) DEFAULT NULL,
  `internal_notes` text,
  `has_custom_stitching` tinyint(1) NOT NULL DEFAULT '0',
  `estimated_delivery_date` date DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `delivered_at` datetime DEFAULT NULL,
  `express_fee` decimal(10,2) NOT NULL DEFAULT '0.00',
  `loyalty_points_used` int NOT NULL DEFAULT '0',
  `loyalty_discount_amount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `store_credit_used` decimal(10,2) NOT NULL DEFAULT '0.00',
  `cancelled_by` varchar(30) DEFAULT NULL,
  `loyalty_points_earned` int NOT NULL DEFAULT '0',
  `loyalty_points_credited` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `order_number` (`order_number`),
  UNIQUE KEY `idempotency_key` (`idempotency_key`),
  KEY `idx_order_user` (`user_id`),
  KEY `idx_order_status` (`status`),
  CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=35 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,'VAS-1796401143517-822',5,'priya@example.com','9845011111','Priya Menon, 14, Indiranagar 100 Feet Road, Bengaluru, Karnataka - 560038 (Ph: 9845011111)','Priya Menon, 14, Indiranagar 100 Feet Road, Bengaluru, Karnataka - 560038 (Ph: 9845011111)','STANDARD',0,'','REFUNDED','REFUNDED','UPI',14999.00,0.00,0.00,0.00,0.00,714.24,14999.00,NULL,'idem-1796401111113-v7ic4l',NULL,0,'2026-12-06','2026-12-04 21:49:04','2026-12-09 16:49:57',NULL,0.00,0,0.00,0.00,NULL,0,0),(2,'VAS-1796403027208-612',8,'pavan1@gmail.com','9900990099','pavan, hyd, hyd, hyd - 500082 (Ph: 9900990099)','pavan, hyd, hyd, hyd - 500082 (Ph: 9900990099)','STANDARD',0,'','DELIVERED','PENDING','UPI',8499.00,0.00,0.00,0.00,0.00,404.71,8499.00,NULL,'idem-1796403009684-j54l2u','',0,'2026-12-08','2026-12-04 22:20:27','2026-12-09 14:51:36','2026-12-09 14:51:36',0.00,0,0.00,0.00,NULL,0,0),(3,'VAS-1796498188959-569',NULL,'jnbhv@bjhn.jh','9009090900','jkhcfgg, hyd, hyd, hyd - 560001 (Ph: 9009090900)','jkhcfgg, hyd, hyd, hyd - 560001 (Ph: 9009090900)','STANDARD',0,'','CANCELLED','FAILED','UPI',999.00,0.00,99.00,0.00,0.00,47.57,1098.00,NULL,'idem-1796498153521-lurtny',NULL,0,'2026-12-08','2026-12-06 00:46:29','2026-12-06 00:47:15',NULL,0.00,0,0.00,0.00,NULL,0,0),(4,'VAS-1796560347418-877',5,'priya@example.com','9900990099','priya, blr, blr, blr - 560035 (Ph: 9900990099)','priya, blr, blr, blr - 560035 (Ph: 9900990099)','STANDARD',0,'','CANCELLED','REFUNDED','UPI',2499.00,0.00,0.00,0.00,0.00,119.00,2499.00,NULL,'idem-1796560339082-zpgs2o',NULL,0,'2026-12-10','2026-12-06 18:02:27','2026-12-06 18:02:39',NULL,0.00,0,0.00,0.00,NULL,0,0),(5,'VAS-1796582708247-498',5,'priya@example.com','9900990099','priya, blr, blr, blr - 560035 (Ph: 9900990099)','priya, blr, blr, blr - 560035 (Ph: 9900990099)','STANDARD',0,'','DELIVERED','REFUNDED','UPI',7498.00,0.00,0.00,0.00,0.00,357.05,7498.00,NULL,'idem-1796582689318-xpyp5q','',0,'2026-12-11','2026-12-07 00:15:08','2026-12-09 17:12:22','2026-12-07 00:15:55',0.00,0,0.00,0.00,NULL,0,0),(6,'VAS-1796796310017-402',8,'pavan1@gmail.com','9090909090','pavan, hyd, hyd, tg - 500085 (Ph: 9090909090)','pavan, hyd, hyd, tg - 500085 (Ph: 9090909090)','EXPRESS',0,'','DELIVERED','PAID','UPI',6499.00,0.00,0.00,0.00,0.00,309.48,6499.00,NULL,'idem-1796796052016-dz4ya4','',0,'2026-12-13','2026-12-09 11:35:10','2026-12-09 17:12:19','2026-12-09 17:12:19',0.00,0,0.00,0.00,NULL,0,0),(7,'VAS-1796798695608-953',8,'pavan1@gmail.com','9090909090','pavan, hyd, hyd, tg - 500082 (Ph: 9090909090)','pavan, hyd, hyd, tg - 500082 (Ph: 9090909090)','STANDARD',0,'','DELIVERED','REFUNDED','CARD',5999.00,599.90,0.00,0.00,0.00,285.67,5399.10,'WELCOME10','idem-1796798655421-j6bhiy','',0,'2026-12-13','2026-12-09 12:14:56','2026-12-09 17:25:19','2026-12-09 14:55:58',0.00,0,0.00,0.00,NULL,0,0),(8,'VAS-1796798835041-439',8,'pavan1@gmail.com','9090909000','pavan, hyd, hyd, tg - 500082 (Ph: 9090909000)','pavan, hyd, hyd, tg - 500082 (Ph: 9090909000)','STANDARD',0,'','DELIVERED','PENDING','COD',5999.00,599.90,0.00,49.00,0.00,285.67,5448.10,'WELCOME10','idem-1796798801347-qbvdlj','',0,'2026-12-13','2026-12-09 12:17:15','2026-12-09 17:12:01','2026-12-09 17:12:01',0.00,0,0.00,0.00,NULL,0,0),(9,'VAS-1796807780700-780',8,'pavan1@gmail.com','9090909090','pavan, hyd, hyd, tg - 500082 (Ph: 9090909090)','pavan, hyd, hyd, tg - 500082 (Ph: 9090909090)','STANDARD',0,'','CANCELLED','PENDING','CARD',1399.00,0.00,99.00,0.00,0.00,66.62,1498.00,NULL,'idem-1796807749932-pgcq6r',NULL,0,'2026-12-13','2026-12-09 14:46:21','2026-12-09 14:54:24',NULL,0.00,0,0.00,0.00,'CUSTOMER',0,0),(10,'VAS-1796811955307-387',8,'pavan1@gmail.com','9009090900','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','STANDARD',0,'','DELIVERED','PAID','UPI',8499.00,849.90,0.00,0.00,1298.00,404.71,8783.10,'WELCOME10','idem-1796811935930-8ospvn','',1,'2026-12-19','2026-12-09 15:55:55','2026-12-09 17:25:17','2026-12-09 17:25:17',0.00,164,164.00,0.00,NULL,0,0),(11,'VAS-1796812067341-782',8,'pavan1@gmail.com','9009090900','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','STANDARD',0,'','CANCELLED','FAILED','CARD',14999.00,1499.90,0.00,0.00,0.00,714.24,13412.10,'WELCOME10','idem-1796812041643-p00qpi',NULL,0,'2026-12-13','2026-12-09 15:57:47','2026-12-09 15:59:33',NULL,0.00,87,87.00,0.00,NULL,0,0),(12,'VAS-1796812260400-889',8,'pavan1@gmail.com','9009090900','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','STANDARD',0,'','CANCELLED','FAILED','NET_BANKING',8499.00,849.90,0.00,0.00,0.00,404.71,7515.10,'WELCOME10','idem-1796812210391-16z1i6',NULL,0,'2026-12-13','2026-12-09 16:01:00','2026-12-09 16:01:06',NULL,0.00,134,134.00,0.00,NULL,0,0),(13,'VAS-1796814729129-792',8,'pavan1@gmail.com','9009090900','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','STANDARD',0,'','PLACED','PENDING','UPI',9999.00,499.95,0.00,0.00,0.00,476.14,9499.05,'WELCOME5','idem-1796814671047-8f1pac',NULL,0,'2026-12-13','2026-12-09 16:42:09','2026-12-09 16:42:09',NULL,0.00,0,0.00,0.00,NULL,0,0),(14,'VAS-1796814759398-321',8,'pavan1@gmail.com','9009090900','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','STANDARD',0,'','DELIVERED','PAID','CARD',9999.00,499.95,0.00,0.00,0.00,476.14,9499.05,'WELCOME5','idem-1796814736190-idiixe','',0,'2026-12-13','2026-12-09 16:42:39','2026-12-09 17:25:13','2026-12-09 17:25:13',0.00,0,0.00,0.00,NULL,0,0),(15,'VAS-1796814810343-844',8,'pavan1@gmail.com','9009090900','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','STANDARD',0,'','REFUNDED','REFUNDED','NET_BANKING',2499.00,249.90,0.00,0.00,0.00,119.00,2155.10,'WELCOME10','idem-1796814787729-y6zzr7','',0,'2026-12-13','2026-12-09 16:43:30','2026-12-09 17:27:47','2026-12-09 16:57:57',0.00,94,94.00,0.00,NULL,0,0),(16,'VAS-1796814867908-402',8,'pavan1@gmail.com','9009090900','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','pavan, hyd, hyd, hyd - 500087 (Ph: 9009090900)','STANDARD',0,'','PAYMENT_FAILED','FAILED','UPI',1399.00,69.95,99.00,0.00,0.00,66.62,1428.05,'WELCOME5','idem-1796814828973-li74pt',NULL,0,'2026-12-13','2026-12-09 16:44:28','2026-12-09 16:44:29',NULL,0.00,0,0.00,0.00,NULL,0,0),(17,'VAS-1796818609233-661',8,'pavan1@gmail.com','9090909090','pavan, hydd, hyd, tgg - 500099 (Ph: 9090909090)','pavan, hydd, hyd, tgg - 500099 (Ph: 9090909090)','STANDARD',0,'','DELIVERED','REFUNDED','COD',11499.00,0.00,0.00,49.00,0.00,547.57,11548.00,NULL,'idem-1796818546513-ao2xgz','',0,'2026-12-13','2026-12-09 17:46:49','2026-12-09 18:08:22','2026-12-09 17:47:36',0.00,0,0.00,0.00,NULL,0,0),(18,'VAS-1796818801739-349',8,'pavan1@gmail.com','9090909090','pavan, hyyydd, hyydd, tgg - 500099 (Ph: 9090909090)','pavan, hyyydd, hyydd, tgg - 500099 (Ph: 9090909090)','STANDARD',0,'','DELIVERED','REFUNDED','UPI',2499.00,0.00,0.00,0.00,0.00,119.00,2499.00,NULL,'idem-1796818777179-qjhy3x','',0,'2026-12-13','2026-12-09 17:50:02','2026-12-09 18:08:19','2026-12-09 17:50:35',0.00,0,0.00,0.00,NULL,0,0),(19,'VAS-1796819952658-991',8,'pavan1@gmail.com','9090909090','pavan, wer, sdfgh, dfgh - 556677 (Ph: 9090909090)','pavan, wer, sdfgh, dfgh - 556677 (Ph: 9090909090)','STANDARD',0,'','DELIVERED','REFUNDED','UPI',999.00,0.00,99.00,0.00,0.00,47.57,1098.00,NULL,'idem-1796819931611-waeag2','',0,'2026-12-13','2026-12-09 18:09:13','2026-12-09 18:28:32','2026-12-09 18:09:35',0.00,0,0.00,0.00,NULL,0,0),(20,'VAS-1796878934912-264',5,'priya@ahaancollection.com','9900990099','priya, blr, blr, blr - 560035 (Ph: 9900990099)','priya, blr, blr, blr - 560035 (Ph: 9900990099)','STANDARD',0,'','REFUNDED','REFUNDED','UPI',499.00,0.00,99.00,0.00,0.00,23.76,598.00,NULL,'idem-1796878901056-absvr3','',0,'2026-12-14','2026-12-10 10:32:15','2026-12-10 10:57:19','2026-12-10 10:55:40',0.00,0,0.00,0.00,NULL,0,0),(21,'VAS-1796881745968-486',5,'priya@ahaancollection.com','9900990099','priya, blr, blr, blr - 560035 (Ph: 9900990099)','priya, blr, blr, blr - 560035 (Ph: 9900990099)','STANDARD',0,'','REFUNDED','REFUNDED','UPI',999.00,0.00,99.00,0.00,0.00,47.57,1098.00,NULL,'idem-1796881736884-adk48t','',0,'2026-12-14','2026-12-10 11:19:06','2026-12-10 11:21:16','2026-12-10 11:19:43',0.00,0,0.00,0.00,NULL,0,0),(22,'VAS-1796896438919-929',5,'priya@ahaancollection.com','9900990099','priya, blr, blr, blr - 560035 (Ph: 9900990099)','priya, blr, blr, blr - 560035 (Ph: 9900990099)','STANDARD',0,'','DELIVERED','PENDING','COD',1399.00,0.00,99.00,49.00,0.00,66.62,1547.00,NULL,'idem-1796896416946-w0x5c8','',0,'2026-12-14','2026-12-10 15:23:59','2026-12-18 00:03:28','2026-12-18 00:03:27',0.00,0,0.00,0.00,NULL,0,0),(23,'VAS-1796896617358-278',5,'priya@ahaancollection.com','9900990099','priya, blr, blr, blr - 560035 (Ph: 9900990099)','priya, blr, blr, blr - 560035 (Ph: 9900990099)','STANDARD',0,'','CONFIRMED','PAID','UPI',14999.00,0.00,0.00,0.00,0.00,714.24,14999.00,NULL,'idem-1796896600982-lyhpc0',NULL,0,'2026-12-14','2026-12-10 15:26:57','2026-12-10 15:28:16',NULL,0.00,0,0.00,0.00,NULL,0,0),(24,'VAS-1797504280268-163',5,'priya@ahaancollection.com','9900990099','priya, blr, blr, blr - 560035 (Ph: 9900990099)','priya, blr, blr, blr - 560035 (Ph: 9900990099)','STANDARD',0,'','PACKED','PAID','UPI',9999.00,0.00,0.00,0.00,0.00,476.14,9999.00,NULL,'idem-1797504253811-601bme','',0,'2026-12-21','2026-12-17 16:14:40','2026-12-18 14:27:42',NULL,0.00,0,0.00,0.00,NULL,0,0),(25,'AHN-1797577821520-246',15,'kumar@gmail.com','9090919191','mr.kumar, hyd, hyd, tg - 500082 (Ph: 9090919191)','mr.kumar, hyd, hyd, tg - 500082 (Ph: 9090919191)','STANDARD',0,'','PARTIALLY_RETURNED','PARTIALLY_REFUNDED','UPI',6797.00,679.70,0.00,0.00,0.00,323.67,6117.30,'WELCOME10','idem-1797577778656-plj20w','',0,'2026-12-22','2026-12-18 12:40:22','2026-12-18 13:10:34','2026-12-18 12:46:56',0.00,0,0.00,0.00,NULL,0,0),(26,'AHN-1797581799791-328',15,'kumari@gmail.com','9090909191','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','STANDARD',0,'','DELIVERED','PAID','UPI',10998.00,2499.00,0.00,0.00,0.00,523.71,8499.00,'BIGBOGO','idem-1797581701118-ylyi97','',0,'2026-12-22','2026-12-18 13:46:40','2026-12-18 13:47:56','2026-12-18 13:47:56',0.00,0,0.00,0.00,NULL,84,0),(27,'AHN-1797581953828-529',15,'kumari@gmail.com','9090909191','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','STANDARD',0,'','DELIVERED','PAID','UPI',4998.00,2499.00,0.00,0.00,0.00,238.00,2499.00,'BIGBOGO','idem-1797581944655-moop77','',0,'2026-12-22','2026-12-18 13:49:14','2026-12-18 13:49:43','2026-12-18 13:49:43',0.00,0,0.00,0.00,NULL,24,0),(28,'AHN-1797583460688-407',15,'kumari@gmail.com','9090909191','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','STANDARD',0,'','PARTIALLY_RETURNED','PARTIALLY_REFUNDED','UPI',17897.00,0.00,0.00,0.00,0.00,852.24,17897.00,NULL,'idem-1797583459118-i6xkt9','',0,'2026-12-22','2026-12-18 14:14:21','2026-12-18 14:16:54','2026-12-18 14:14:57',0.00,0,0.00,0.00,NULL,13,0),(29,'AHN-1797588275659-901',15,'kumari@gmail.com','9090909191','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','STANDARD',0,'','PLACED','PENDING','UPI',2898.00,1399.00,99.00,0.00,0.00,138.00,1598.00,'BIGBOGO','idem-1797588252832-0yajoq',NULL,0,'2026-12-22','2026-12-18 15:34:36','2026-12-18 15:34:36',NULL,0.00,0,0.00,0.00,NULL,0,0),(30,'AHN-1797588282979-728',15,'kumari@gmail.com','9090909191','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','STANDARD',0,'','DELIVERED','PAID','CARD',2898.00,1399.00,99.00,0.00,0.00,138.00,1598.00,'BIGBOGO','idem-1797588279664-t5j0ls','',0,'2026-12-22','2026-12-18 15:34:43','2026-12-18 15:35:14','2026-12-18 15:35:14',0.00,0,0.00,0.00,NULL,15,0),(31,'AHN-1797588377482-511',15,'kumari@gmail.com','9090909191','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','STANDARD',0,'','PARTIALLY_RETURNED','PARTIALLY_REFUNDED','NET_BANKING',4697.00,0.00,0.00,0.00,0.00,223.66,4697.00,NULL,'idem-1797588371857-ntsbti','',0,'2026-12-22','2026-12-18 15:36:17','2026-12-18 16:07:34','2026-12-18 15:36:38',0.00,0,0.00,0.00,NULL,30,0),(32,'AHN-1797588511602-745',15,'kumari@gmail.com','9090909191','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','STANDARD',0,'','DELIVERED','PAID','UPI',3298.00,1319.20,99.00,0.00,0.00,157.05,2077.80,'HAPPY40','idem-1797588454606-dh972l','',0,'2026-12-22','2026-12-18 15:38:32','2026-12-18 15:40:13','2026-12-18 15:40:13',0.00,0,0.00,0.00,NULL,20,0),(33,'AHN-1797588583173-250',15,'kumari@gmail.com','9090909191','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','kumari, hyd, hyd, tg - 500082 (Ph: 9090909191)','STANDARD',0,'','PARTIALLY_RETURNED','PARTIALLY_REFUNDED','UPI',6396.00,500.00,0.00,0.00,0.00,304.57,5896.00,'FESTIVE500','idem-1797588569684-romxto','',0,'2026-12-22','2026-12-18 15:39:43','2026-12-18 16:07:36','2026-12-18 15:40:09',0.00,0,0.00,0.00,NULL,47,0),(34,'AHN-1797590183217-320',16,'swathy@gmail.com','9900990099','swathy, blr, blr, blr - 560035 (Ph: 9900990099)','swathy, blr, blr, blr - 560035 (Ph: 9900990099)','STANDARD',0,'','DELIVERED','PAID','UPI',2897.00,289.70,0.00,0.00,0.00,137.95,2607.30,'WELCOME10','idem-1797590153323-vjziaj','',0,'2026-12-22','2026-12-18 16:06:23','2026-12-18 16:07:47','2026-12-18 16:07:47',0.00,0,0.00,0.00,NULL,26,0);
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `otp_tokens`
--

DROP TABLE IF EXISTS `otp_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `otp_tokens` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `identifier` varchar(160) NOT NULL,
  `purpose` varchar(40) NOT NULL,
  `code` varchar(16) NOT NULL,
  `expires_at` datetime NOT NULL,
  `used` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_otp_identifier_purpose` (`identifier`,`purpose`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `otp_tokens`
--

LOCK TABLES `otp_tokens` WRITE;
/*!40000 ALTER TABLE `otp_tokens` DISABLE KEYS */;
INSERT INTO `otp_tokens` VALUES (1,'pavan@gmail.com','VERIFY','980295','2026-12-04 22:17:22',0,'2026-12-04 22:07:22'),(2,'9493927139','LOGIN','596432','2026-12-04 22:17:58',0,'2026-12-04 22:07:58'),(3,'9493927139','LOGIN','726127','2026-12-04 22:18:14',1,'2026-12-04 22:08:14'),(4,'pavan1@gmail.com','VERIFY','608241','2026-12-04 22:19:17',1,'2026-12-04 22:09:17'),(5,'govardhankosuri@gmail.com','VERIFY','739019','2026-12-09 12:32:47',0,'2026-12-09 12:22:47'),(6,'9652368186','LOGIN','625756','2026-12-09 12:35:15',1,'2026-12-09 12:25:15'),(7,'kumar@gm.com','VERIFY','972321','2026-12-10 11:35:03',1,'2026-12-10 11:25:03'),(8,'9090909091','LOGIN','669617','2026-12-10 15:23:34',1,'2026-12-10 15:13:34'),(9,'9090909091','LOGIN','370971','2026-12-18 10:23:50',1,'2026-12-18 10:13:50'),(10,'8989898989','LOGIN','060891','2026-12-18 10:24:53',1,'2026-12-18 10:14:53'),(11,'9493927139','LOGIN','546044','2026-12-18 10:25:38',1,'2026-12-18 10:15:38'),(12,'9090909090','LOGIN','253838','2026-12-18 12:18:36',0,'2026-12-18 12:08:36'),(13,'7897897899','LOGIN','205655','2026-12-18 12:18:52',0,'2026-12-18 12:08:52'),(14,'7897897898','LOGIN','910726','2026-12-18 12:19:22',0,'2026-12-18 12:09:22'),(15,'7897897899','LOGIN','465755','2026-12-18 12:23:04',0,'2026-12-18 12:13:04'),(16,'kumar@gmail.com','VERIFY','224621','2026-12-18 12:47:33',1,'2026-12-18 12:37:33'),(17,'swathy@gmail.com','VERIFY','807307','2026-12-18 14:56:24',1,'2026-12-18 14:46:24'),(18,'rakhi@gmail.com','VERIFY','683080','2026-12-18 18:25:09',1,'2026-12-18 18:15:09');
/*!40000 ALTER TABLE `otp_tokens` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payments`
--

DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `gateway_provider` varchar(40) NOT NULL,
  `gateway_reference` varchar(120) DEFAULT NULL,
  `method` varchar(30) NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'INITIATED',
  `failure_reason` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_payment_order` (`order_id`),
  CONSTRAINT `fk_payment_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payments`
--

LOCK TABLES `payments` WRITE;
/*!40000 ALTER TABLE `payments` DISABLE KEYS */;
INSERT INTO `payments` VALUES (1,1,'sandbox','PAY-3B04191A-8C4','UPI',14999.00,'SUCCESS',NULL,'2026-12-04 21:49:04','2026-12-04 21:49:12'),(2,2,'sandbox','PAY-1C263732-0A3','UPI',8499.00,'INITIATED',NULL,'2026-12-04 22:20:27','2026-12-04 22:20:27'),(3,3,'sandbox','PAY-48AEB1DA-7F3','UPI',1098.00,'FAILED','User cancelled or bank declined','2026-12-06 00:46:29','2026-12-06 00:47:15'),(4,4,'sandbox','PAY-025C9551-B81','UPI',2499.00,'SUCCESS',NULL,'2026-12-06 18:02:27','2026-12-06 18:02:29'),(5,5,'sandbox','PAY-19BF518D-047','UPI',7498.00,'SUCCESS',NULL,'2026-12-07 00:15:08','2026-12-07 00:15:15'),(6,6,'sandbox','PAY-8E67FC03-1AF','UPI',6499.00,'SUCCESS',NULL,'2026-12-09 11:35:10','2026-12-09 11:35:36'),(7,7,'sandbox','PAY-6E909315-E9A','CARD',5399.10,'INITIATED',NULL,'2026-12-09 12:14:56','2026-12-09 12:14:56'),(8,9,'sandbox','PAY-EA024EF0-00F','CARD',1498.00,'INITIATED',NULL,'2026-12-09 14:46:21','2026-12-09 14:46:21'),(9,10,'sandbox','PAY-83F97191-FA9','UPI',8783.10,'SUCCESS',NULL,'2026-12-09 15:55:55','2026-12-09 15:56:01'),(10,11,'sandbox','PAY-81AEC1E4-5A7','CARD',13412.10,'FAILED','User cancelled or bank declined','2026-12-09 15:57:47','2026-12-09 15:59:33'),(11,12,'sandbox','PAY-B04B7D82-8D0','NET_BANKING',7515.10,'FAILED','User cancelled or bank declined','2026-12-09 16:01:00','2026-12-09 16:01:06'),(12,13,'sandbox','PAY-7715D1E0-4AD','UPI',9499.05,'INITIATED',NULL,'2026-12-09 16:42:09','2026-12-09 16:42:09'),(13,14,'sandbox','PAY-C7E20AEE-02A','CARD',9499.05,'SUCCESS',NULL,'2026-12-09 16:42:39','2026-12-09 16:42:44'),(14,15,'sandbox','PAY-01CC7EC7-BDE','NET_BANKING',2155.10,'SUCCESS',NULL,'2026-12-09 16:43:30','2026-12-09 16:43:36'),(15,16,'sandbox','PAY-DA22114F-E87','UPI',1428.05,'FAILED','User cancelled or bank declined','2026-12-09 16:44:28','2026-12-09 16:44:29'),(16,18,'sandbox','PAY-AABF65C2-DF3','UPI',2499.00,'SUCCESS',NULL,'2026-12-09 17:50:02','2026-12-09 17:50:06'),(17,19,'sandbox','PAY-2D3A255D-A9E','UPI',1098.00,'SUCCESS',NULL,'2026-12-09 18:09:13','2026-12-09 18:09:17'),(18,20,'sandbox','PAY-49BD186E-F85','UPI',598.00,'SUCCESS',NULL,'2026-12-10 10:32:15','2026-12-10 10:32:19'),(19,21,'sandbox','PAY-B9C58489-072','UPI',1098.00,'SUCCESS',NULL,'2026-12-10 11:19:06','2026-12-10 11:19:09'),(20,23,'sandbox','PAY-F05DB6C4-B0D','UPI',14999.00,'SUCCESS',NULL,'2026-12-10 15:26:57','2026-12-10 15:28:16'),(21,24,'RAZORPAY_DUMMY','order_dummy_1797504280406','UPI',9999.00,'SUCCESS',NULL,'2026-12-17 16:14:40','2026-12-17 16:15:06'),(22,25,'RAZORPAY_DUMMY','order_dummy_1797577821618','UPI',6117.30,'SUCCESS',NULL,'2026-12-18 12:40:22','2026-12-18 12:40:24'),(23,26,'RAZORPAY_DUMMY','order_dummy_1797581799884','UPI',8499.00,'SUCCESS',NULL,'2026-12-18 13:46:40','2026-12-18 13:46:42'),(24,27,'RAZORPAY_DUMMY','order_dummy_1797581953871','UPI',2499.00,'SUCCESS',NULL,'2026-12-18 13:49:14','2026-12-18 13:49:15'),(25,28,'RAZORPAY_DUMMY','order_dummy_1797583460733','UPI',17897.00,'SUCCESS',NULL,'2026-12-18 14:14:21','2026-12-18 14:14:22'),(26,29,'RAZORPAY_DUMMY','order_dummy_1797588275871','UPI',1598.00,'INITIATED',NULL,'2026-12-18 15:34:36','2026-12-18 15:34:36'),(27,30,'RAZORPAY_DUMMY','order_dummy_1797588283131','CARD',1598.00,'SUCCESS',NULL,'2026-12-18 15:34:43','2026-12-18 15:34:47'),(28,31,'RAZORPAY_DUMMY','order_dummy_1797588377611','NET_BANKING',4697.00,'SUCCESS',NULL,'2026-12-18 15:36:18','2026-12-18 15:36:20'),(29,32,'RAZORPAY_DUMMY','order_dummy_1797588511695','UPI',2077.80,'SUCCESS',NULL,'2026-12-18 15:38:32','2026-12-18 15:38:35'),(30,33,'RAZORPAY_DUMMY','order_dummy_1797588583286','UPI',5896.00,'SUCCESS',NULL,'2026-12-18 15:39:43','2026-12-18 15:39:46'),(31,34,'RAZORPAY_DUMMY','order_dummy_1797590183396','UPI',2607.30,'SUCCESS',NULL,'2026-12-18 16:06:23','2026-12-18 16:06:27');
/*!40000 ALTER TABLE `payments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_collections`
--

DROP TABLE IF EXISTS `product_collections`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_collections` (
  `product_id` bigint NOT NULL,
  `collection_id` bigint NOT NULL,
  PRIMARY KEY (`product_id`,`collection_id`),
  KEY `fk_pc_collection` (`collection_id`),
  CONSTRAINT `fk_pc_collection` FOREIGN KEY (`collection_id`) REFERENCES `collections` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_pc_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_collections`
--

LOCK TABLES `product_collections` WRITE;
/*!40000 ALTER TABLE `product_collections` DISABLE KEYS */;
INSERT INTO `product_collections` VALUES (3,1),(4,1),(9,1),(10,1),(1,2),(6,2),(7,2),(10,2),(1,3),(8,3),(4,4),(6,4),(10,4),(3,5),(7,5);
/*!40000 ALTER TABLE `product_collections` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_media`
--

DROP TABLE IF EXISTS `product_media`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_media` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `url` varchar(600) NOT NULL,
  `media_type` varchar(20) NOT NULL DEFAULT 'IMAGE',
  `alt_text` varchar(255) DEFAULT NULL,
  `sort_order` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `fk_media_product` (`product_id`),
  CONSTRAINT `fk_media_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_media`
--

LOCK TABLES `product_media` WRITE;
/*!40000 ALTER TABLE `product_media` DISABLE KEYS */;
INSERT INTO `product_media` VALUES (1,1,'/images/products/p1-kanjeevaram-front.jpg','IMAGE','Royal Crimson Kanjeevaram Silk Saree front drape',1),(4,3,'/images/products/p3-cotton-ivory.jpg','IMAGE','Jaipur Ivory Cotton Mulmul Saree',1),(5,4,'/images/products/p4-georgette-blush.jpg','IMAGE','Blush Rose Sequin Georgette Saree',1),(6,5,'/images/products/p5-chiffon-sapphire.jpg','IMAGE','Midnight Sapphire Chiffon Saree',1),(7,6,'/images/products/p6-anarkali-champagne.jpg','IMAGE','Zardozi Champagne Anarkali Ethnic Dress',1),(8,7,'/images/products/p7-kurti-indigo.jpg','IMAGE','Indigo Handblock Cotton Kurti',1),(9,8,'/images/products/p8-gown-wine.jpg','IMAGE','Velvet Wine Evening Reception Gown',1),(10,9,'/images/products/p9-western-sage.jpg','IMAGE','Sage Green Linen Wrap Western Dress',1),(11,10,'/images/products/p10-predraped-ruby.jpg','IMAGE','Ruby Red Silk Designer Pre-Draped Saree',1),(12,11,'http://localhost:8080/uploads/products/7933d713-599.webp','IMAGE','jeanss',1),(13,13,'http://localhost:8080/uploads/products/e5d5f52c-b76.jpg','IMAGE','t shirt',1),(14,13,'http://localhost:8080/uploads/products/cf0f72bb-459.jpg','IMAGE','t shirt',2),(16,13,'http://localhost:8080/uploads/products/19118205-b90.mp4','VIDEO','t shirt',1),(18,15,'http://localhost:8080/uploads/products/7dece65f-491.jfif','IMAGE','saree',1),(19,16,'http://localhost:8080/uploads/products/5a2596c4-b04.jfif','IMAGE','dress',1),(20,22,'http://localhost:8080/uploads/products/76c3a7d5-025.jfif','IMAGE','party dress',1),(21,2,'http://localhost:8080/uploads/products/4ee053ed-eae.jfif','IMAGE','Varanasi Emerald Banarasi Brocade Saree',1),(22,23,'http://localhost:8080/uploads/products/810080c0-981.webp','IMAGE','silk',1),(23,24,'http://localhost:8080/uploads/products/858489b2-ffe.jpg','IMAGE','silk sareess',1),(24,25,'http://localhost:8080/uploads/products/58e67efa-0a4.webp','IMAGE','silk saree',1),(25,26,'http://localhost:8080/uploads/products/be9c57ac-749.webp','IMAGE','silk sare',1),(26,27,'http://localhost:8080/uploads/products/93dd8e9d-110.webp','IMAGE','silk sareee',1),(27,30,'http://localhost:8080/uploads/products/9ac7a544-950.webp','IMAGE','silk sareesss',1),(28,30,'http://localhost:8080/uploads/products/fc45c856-7e5.webp','IMAGE','silk sareesss',2);
/*!40000 ALTER TABLE `product_media` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_questions`
--

DROP TABLE IF EXISTS `product_questions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_questions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `user_id` bigint DEFAULT NULL,
  `asker_name` varchar(100) NOT NULL,
  `question` varchar(500) NOT NULL,
  `answer` varchar(1000) DEFAULT NULL,
  `answered_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_pq_product` (`product_id`),
  CONSTRAINT `fk_pq_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_questions`
--

LOCK TABLES `product_questions` WRITE;
/*!40000 ALTER TABLE `product_questions` DISABLE KEYS */;
/*!40000 ALTER TABLE `product_questions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(200) NOT NULL,
  `slug` varchar(220) NOT NULL,
  `description` text,
  `category_id` bigint NOT NULL,
  `product_type` varchar(20) NOT NULL DEFAULT 'SAREE',
  `fabric` varchar(80) DEFAULT NULL,
  `occasion` varchar(80) DEFAULT NULL,
  `pattern` varchar(80) DEFAULT NULL,
  `work_type` varchar(80) DEFAULT NULL,
  `brand` varchar(100) DEFAULT 'Vastra',
  `base_price` decimal(10,2) NOT NULL,
  `mrp` decimal(10,2) NOT NULL,
  `gst_rate` decimal(5,2) NOT NULL DEFAULT '5.00',
  `hsn_code` varchar(20) DEFAULT '5407',
  `dimensions` varchar(160) DEFAULT NULL,
  `care_instructions` varchar(500) DEFAULT NULL,
  `saree_length_meters` decimal(4,2) DEFAULT NULL,
  `blouse_piece_included` tinyint(1) DEFAULT '1',
  `blouse_length_meters` decimal(4,2) DEFAULT NULL,
  `fall_pico_available` tinyint(1) DEFAULT '1',
  `fit_type` varchar(60) DEFAULT NULL,
  `dress_length` varchar(60) DEFAULT NULL,
  `size_chart_json` text,
  `returnable` tinyint(1) NOT NULL DEFAULT '1',
  `final_sale` tinyint(1) NOT NULL DEFAULT '0',
  `popularity_score` int NOT NULL DEFAULT '0',
  `average_rating` decimal(3,2) NOT NULL DEFAULT '0.00',
  `review_count` int NOT NULL DEFAULT '0',
  `status` varchar(30) NOT NULL DEFAULT 'PUBLISHED',
  `seo_title` varchar(180) DEFAULT NULL,
  `seo_description` varchar(320) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `slug` (`slug`),
  KEY `fk_product_category` (`category_id`),
  KEY `idx_product_status_cat` (`status`,`category_id`),
  KEY `idx_product_fabric` (`fabric`),
  KEY `idx_product_occasion` (`occasion`),
  CONSTRAINT `fk_product_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,'Royal Crimson Kanjeevaram Silk Saree','royal-crimson-kanjeevaram-silk-saree','Handwoven pure mulberry silk Kanjeevaram saree featuring temple border and rich gold zari pallu.',8,'SAREE','Silk','Wedding','Traditional Border','Zari','Ahaan Heritage',14999.00,18999.00,5.00,'5007','5.5m Saree + 0.8m Blouse','Dry clean only. Store wrapped in muslin cloth away from direct sunlight.',5.50,1,0.80,1,NULL,NULL,NULL,1,0,98,4.85,2,'PUBLISHED',NULL,NULL,'2026-12-04 21:32:38','2026-12-09 18:25:45'),(2,'Varanasi Emerald Banarasi Brocade Saree','varanasi-emerald-banarasi-brocade-saree','Rich emerald green Banarasi silk saree woven with intricate kadhua floral jaal in antique gold zari.',7,'SAREE','Silk','Festive','Floral Jaal','Zari','Ahaan Heritage',11499.00,14500.00,5.00,'5007','5.5m Saree + 0.85m Blouse','Dry clean only. Steam press on reverse.',5.50,1,0.85,1,NULL,NULL,NULL,1,0,92,4.70,1,'DELETED',NULL,NULL,'2026-12-04 21:32:38','2026-12-18 00:31:24'),(3,'Jaipur Ivory Cotton Mulmul Saree','jaipur-ivory-cotton-mulmul-saree','Featherlight handblock-printed cotton mulmul saree with indigo floral motifs for effortless daytime wear.',4,'SAREE','Cotton','Casual','Floral Print','Print','Ahaan Looms',2499.00,3299.00,5.00,'5208','5.5m Saree + 0.8m Blouse','Gentle hand wash in cold water with mild detergent. Dry in shade.',5.50,1,0.80,1,NULL,NULL,NULL,1,0,85,4.60,1,'PUBLISHED',NULL,NULL,'2026-12-04 21:32:38','2026-12-09 18:25:45'),(4,'Blush Rose Sequin Georgette Saree','blush-rose-sequin-georgette-saree','Contemporary blush pink pure georgette saree accented with delicate tonal sequin and thread embroidery.',5,'SAREE','Georgette','Party','Solid with Border','Embroidery','Ahaan Studio',5999.00,7999.00,5.00,'5407','5.5m Saree + 0.8m Blouse','Dry clean recommended.',5.50,1,0.80,1,NULL,NULL,NULL,1,0,89,4.50,0,'PUBLISHED',NULL,NULL,'2026-12-04 21:32:38','2026-12-09 18:25:45'),(5,'Midnight Sapphire Chiffon Saree','midnight-sapphire-chiffon-saree','Fluid midnight blue chiffon saree with subtle zari piping and unstitched satin-silk blouse.',6,'SAREE','Chiffon','Party','Solid','Zari','Ahaan Studio',3899.00,4999.00,5.00,'5407','5.5m Saree + 0.8m Blouse','Dry clean only.',5.50,1,0.80,1,NULL,NULL,NULL,1,0,74,4.40,0,'PUBLISHED',NULL,NULL,'2026-12-04 21:32:38','2026-12-09 18:25:45'),(6,'Zardozi Champagne Anarkali Ethnic Dress','zardozi-champagne-anarkali-ethnic-dress','Floor-sweeping champagne Chanderi silk Anarkali dress with hand-embroidered zardozi neckline and matching dupatta.',12,'DRESS','Silk','Festive','Embroidered Yoke','Embroidery','Ahaan Couture',6499.00,8499.00,5.00,'6204','Full Length 54 inches','Dry clean only.',NULL,0,NULL,0,'Flared','Maxi (54 in)',NULL,1,0,91,4.80,1,'PUBLISHED',NULL,NULL,'2026-12-04 21:32:38','2026-12-09 18:25:45'),(7,'Indigo Handblock Cotton Kurti','indigo-handblock-cotton-kurti','Straight-cut pure cotton kurti featuring traditional Dabu indigo prints and wooden button placket.',14,'DRESS','Cotton','Casual','Handblock Print','Print','Ahaan Looms',1399.00,1899.00,5.00,'6206','Length 44 inches','Machine wash cold gentle cycle.',NULL,0,NULL,0,'Regular','Knee Length (44 in)',NULL,1,0,88,4.65,1,'PUBLISHED',NULL,NULL,'2026-12-04 21:32:38','2026-12-09 18:25:45'),(8,'Velvet Wine Evening Reception Gown','velvet-wine-evening-reception-gown','Sculpted wine-toned silk-velvet evening gown with hand-beaded bodice and dramatic drape.',15,'DRESS','Velvet','Wedding','Beaded Bodice','Embroidery','Ahaan Couture',9999.00,12999.00,5.00,'6204','Length 58 inches','Dry clean only.',NULL,0,NULL,0,'A-Line','Floor Length (58 in)',NULL,1,0,82,4.90,0,'PUBLISHED',NULL,NULL,'2026-12-04 21:32:38','2026-12-09 18:25:45'),(9,'Sage Green Linen Wrap Western Dress','sage-green-linen-wrap-western-dress','Breathable sage green linen-cotton wrap midi dress with adjustable waist tie and side pockets.',13,'DRESS','Linen','Casual','Solid','Minimal','Ahaan Studio',2799.00,3499.00,5.00,'6204','Length 46 inches','Gentle wash cold, steam iron.',NULL,0,NULL,0,'Relaxed Wrap','Midi (46 in)',NULL,1,0,79,4.55,0,'PUBLISHED',NULL,NULL,'2026-12-04 21:32:38','2026-12-09 18:25:45'),(10,'Ruby Red Silk Designer Pre-Draped Saree','ruby-red-silk-designer-pre-draped-saree','Effortless 1-minute pre-stitched ruby red silk saree with belted waist and embroidered blouse.',9,'SAREE','Silk','Party','Pre-Draped','Embroidery','Ahaan Couture',8499.00,10999.00,5.00,'5007','Pre-draped 5.5m','Dry clean only.',5.50,1,0.85,0,NULL,NULL,NULL,1,0,95,4.75,0,'PUBLISHED',NULL,NULL,'2026-12-04 21:32:38','2026-12-09 18:25:45'),(11,'jeanss','jeanss','',13,'DRESS','','Festive',NULL,'Zari','Ahaan Collection',999.00,1999.00,5.00,'5407',NULL,NULL,NULL,1,NULL,1,NULL,NULL,NULL,1,0,0,0.00,0,'PUBLISHED',NULL,NULL,'2026-12-06 00:40:27','2026-12-09 18:25:45'),(13,'t shirt','t-shirt','',13,'DRESS','cotton','Festive',NULL,'Zari','Ahaan Collection',499.00,899.00,5.00,'5407',NULL,NULL,NULL,1,NULL,1,NULL,NULL,NULL,1,0,0,0.00,0,'PUBLISHED',NULL,NULL,'2026-12-09 09:43:20','2026-12-09 18:25:45'),(15,'saree','saree','',5,'SAREE','Silk','Festive',NULL,'Zari','Ahaan Collection',9999.00,9999.00,5.00,'5407',NULL,NULL,NULL,1,NULL,1,NULL,NULL,NULL,1,0,0,0.00,0,'PUBLISHED',NULL,NULL,'2026-12-10 16:11:04','2026-12-10 16:11:04'),(16,'dress','dress','',10,'DRESS','Silk','Festive',NULL,'Zari','Ahaan Collection',5999.00,5999.00,5.00,'5407',NULL,NULL,NULL,1,NULL,1,NULL,NULL,NULL,1,0,0,0.00,0,'PUBLISHED',NULL,NULL,'2026-12-10 18:00:42','2026-12-10 18:00:42'),(22,'party dress','party-dress','',11,'DRESS','Silk','Festive',NULL,'Zari','Ahaan Collection',3999.00,3999.00,5.00,'5407',NULL,NULL,NULL,1,NULL,1,NULL,NULL,NULL,1,0,0,0.00,0,'PUBLISHED',NULL,NULL,'2026-12-10 18:11:57','2026-12-10 18:11:57'),(23,'silk','silk','',3,'SAREE','Silk','Festive',NULL,'Zari','Ahaan Collection',1399.00,2399.00,5.00,'5407',NULL,NULL,NULL,1,NULL,1,NULL,NULL,NULL,1,0,0,0.00,0,'PUBLISHED',NULL,NULL,'2026-12-17 22:58:26','2026-12-17 22:58:26'),(24,'silk sareess','silk-sareess','',3,'SAREE','Silk','Festive',NULL,'Zari','Ahaan Collection',1499.00,2599.00,5.00,'5407',NULL,NULL,NULL,1,NULL,1,NULL,NULL,NULL,1,0,0,0.00,0,'PUBLISHED',NULL,NULL,'2026-12-17 23:40:09','2026-12-17 23:40:09'),(25,'silk saree','silk-saree','',3,'SAREE','Silk','Festive',NULL,'Zari','Ahaan Collection',1699.00,2599.00,5.00,'5407',NULL,NULL,NULL,1,NULL,1,NULL,NULL,NULL,1,0,0,0.00,0,'PUBLISHED',NULL,NULL,'2026-12-17 23:40:37','2026-12-17 23:40:37'),(26,'silk sare','silk-sare','',3,'SAREE','Silk','Festive',NULL,'Zari','Ahaan Collection',1599.00,2799.00,5.00,'5407',NULL,NULL,NULL,1,NULL,1,NULL,NULL,NULL,1,0,0,0.00,0,'PUBLISHED',NULL,NULL,'2026-12-17 23:41:15','2026-12-17 23:41:15'),(27,'silk sareee','silk-sareee','',3,'SAREE','Silk','Festive',NULL,'Zari','Ahaan Collection',1399.00,1999.00,5.00,'5407',NULL,NULL,NULL,1,NULL,1,NULL,NULL,NULL,1,0,0,0.00,0,'PUBLISHED',NULL,NULL,'2026-12-17 23:41:45','2026-12-17 23:41:45'),(30,'silk sareesss','silk-sareesss','',3,'SAREE','Silk','Festive',NULL,'Zari','Ahaan Collection',1899.00,1999.00,5.00,'5407',NULL,NULL,NULL,1,NULL,1,NULL,NULL,NULL,1,0,0,0.00,0,'PUBLISHED',NULL,NULL,'2026-12-17 23:44:03','2026-12-17 23:44:03');
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `recently_viewed`
--

DROP TABLE IF EXISTS `recently_viewed`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recently_viewed` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `session_id` varchar(120) DEFAULT NULL,
  `product_id` bigint NOT NULL,
  `viewed_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_rv_product` (`product_id`),
  CONSTRAINT `fk_rv_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=222 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `recently_viewed`
--

LOCK TABLES `recently_viewed` WRITE;
/*!40000 ALTER TABLE `recently_viewed` DISABLE KEYS */;
INSERT INTO `recently_viewed` VALUES (1,5,'sess_sd5fcpsur81796399999495',1,'2026-12-04 21:42:42'),(2,5,'sess_sd5fcpsur81796399999495',1,'2026-12-04 21:42:42'),(3,5,'sess_sd5fcpsur81796399999495',1,'2026-12-04 21:42:51'),(4,5,'sess_sd5fcpsur81796399999495',1,'2026-12-04 21:42:51'),(5,5,'sess_sd5fcpsur81796399999495',3,'2026-12-04 21:42:58'),(6,5,'sess_sd5fcpsur81796399999495',3,'2026-12-04 21:42:58'),(7,5,'sess_sd5fcpsur81796399999495',6,'2026-12-04 21:44:03'),(8,5,'sess_sd5fcpsur81796399999495',6,'2026-12-04 21:44:03'),(9,5,'sess_sd5fcpsur81796399999495',1,'2026-12-04 21:44:07'),(10,5,'sess_sd5fcpsur81796399999495',1,'2026-12-04 21:44:07'),(11,5,'sess_sd5fcpsur81796399999495',1,'2026-12-04 21:45:30'),(12,5,'sess_sd5fcpsur81796399999495',1,'2026-12-04 21:47:27'),(13,5,'sess_sd5fcpsur81796399999495',1,'2026-12-04 21:47:27'),(14,8,'sess_sd5fcpsur81796399999495',10,'2026-12-04 22:09:34'),(15,8,'sess_sd5fcpsur81796399999495',10,'2026-12-04 22:09:34'),(16,NULL,'sess_sd5fcpsur81796399999495',1,'2026-12-06 00:28:38'),(17,NULL,'sess_sd5fcpsur81796399999495',1,'2026-12-06 00:28:38'),(18,NULL,'sess_sd5fcpsur81796399999495',1,'2026-12-06 00:31:43'),(19,NULL,'sess_sd5fcpsur81796399999495',1,'2026-12-06 00:35:33'),(20,NULL,'sess_sd5fcpsur81796399999495',1,'2026-12-06 00:35:33'),(21,NULL,'sess_grdrw76rg21796498052615',11,'2026-12-06 00:44:20'),(22,NULL,'sess_grdrw76rg21796498052615',11,'2026-12-06 00:44:20'),(23,NULL,'sess_grdrw76rg21796498052615',1,'2026-12-06 00:50:57'),(24,NULL,'sess_grdrw76rg21796498052615',1,'2026-12-06 00:50:57'),(25,NULL,'sess_grdrw76rg21796498052615',10,'2026-12-06 01:08:34'),(26,NULL,'sess_grdrw76rg21796498052615',10,'2026-12-06 01:08:34'),(27,5,'sess_grdrw76rg21796498052615',10,'2026-12-06 01:09:13'),(28,5,'sess_grdrw76rg21796498052615',10,'2026-12-06 01:09:13'),(29,NULL,'sess_grdrw76rg21796498052615',11,'2026-12-06 01:16:00'),(30,NULL,'sess_grdrw76rg21796498052615',11,'2026-12-06 01:16:00'),(31,NULL,'sess_grdrw76rg21796498052615',11,'2026-12-06 01:16:11'),(32,NULL,'sess_grdrw76rg21796498052615',11,'2026-12-06 01:16:12'),(33,NULL,'sess_grdrw76rg21796498052615',11,'2026-12-06 01:16:12'),(34,NULL,'sess_grdrw76rg21796498052615',11,'2026-12-06 01:16:13'),(35,NULL,'sess_grdrw76rg21796498052615',11,'2026-12-06 01:16:13'),(36,NULL,'sess_grdrw76rg21796498052615',11,'2026-12-06 01:16:13'),(37,NULL,'sess_grdrw76rg21796498052615',11,'2026-12-06 01:16:39'),(38,NULL,'sess_grdrw76rg21796498052615',11,'2026-12-06 01:16:39'),(39,NULL,'sess_grdrw76rg21796498052615',6,'2026-12-06 01:20:55'),(40,NULL,'sess_grdrw76rg21796498052615',6,'2026-12-06 01:20:55'),(41,5,'sess_sd5fcpsur81796399999495',5,'2026-12-06 18:01:55'),(42,5,'sess_sd5fcpsur81796399999495',5,'2026-12-06 18:01:55'),(43,5,'sess_sd5fcpsur81796399999495',3,'2026-12-06 18:02:13'),(44,5,'sess_sd5fcpsur81796399999495',3,'2026-12-06 18:02:13'),(45,5,'sess_grdrw76rg21796498052615',11,'2026-12-06 18:56:06'),(46,5,'sess_grdrw76rg21796498052615',11,'2026-12-06 18:56:06'),(47,5,'sess_sd5fcpsur81796399999495',6,'2026-12-07 00:14:46'),(48,5,'sess_sd5fcpsur81796399999495',6,'2026-12-07 00:14:47'),(49,NULL,'sess_rfccgam4ua1796789641965',13,'2026-12-09 09:44:17'),(50,NULL,'sess_rfccgam4ua1796789641965',13,'2026-12-09 09:44:18'),(51,NULL,'sess_rfccgam4ua1796789641965',13,'2026-12-09 09:54:30'),(52,NULL,'sess_rfccgam4ua1796789641965',13,'2026-12-09 09:54:31'),(53,NULL,'sess_rfccgam4ua1796789641965',10,'2026-12-09 10:51:35'),(54,NULL,'sess_rfccgam4ua1796789641965',10,'2026-12-09 10:51:35'),(55,NULL,'sess_rfccgam4ua1796789641965',1,'2026-12-09 10:51:58'),(56,NULL,'sess_rfccgam4ua1796789641965',1,'2026-12-09 10:51:58'),(57,NULL,'sess_sd5fcpsur81796399999495',13,'2026-12-09 10:55:24'),(58,NULL,'sess_sd5fcpsur81796399999495',13,'2026-12-09 10:55:24'),(59,5,'sess_sd5fcpsur81796399999495',5,'2026-12-09 11:26:43'),(60,5,'sess_sd5fcpsur81796399999495',5,'2026-12-09 11:26:43'),(61,8,'sess_sd5fcpsur81796399999495',6,'2026-12-09 11:30:32'),(62,8,'sess_sd5fcpsur81796399999495',6,'2026-12-09 11:30:32'),(63,8,'sess_sd5fcpsur81796399999495',4,'2026-12-09 12:07:54'),(64,8,'sess_sd5fcpsur81796399999495',4,'2026-12-09 12:07:54'),(65,8,'sess_sd5fcpsur81796399999495',4,'2026-12-09 12:16:33'),(66,8,'sess_sd5fcpsur81796399999495',4,'2026-12-09 12:16:33'),(67,9,'sess_9pdm28hwki1796799058835',11,'2026-12-09 12:27:25'),(68,9,'sess_9pdm28hwki1796799058835',11,'2026-12-09 12:27:26'),(69,5,'sess_grdrw76rg21796498052615',11,'2026-12-09 13:06:15'),(70,5,'sess_grdrw76rg21796498052615',11,'2026-12-09 13:06:16'),(71,5,'sess_grdrw76rg21796498052615',13,'2026-12-09 13:12:46'),(72,5,'sess_grdrw76rg21796498052615',13,'2026-12-09 13:12:46'),(73,NULL,'sess_grdrw76rg21796498052615',10,'2026-12-09 13:14:14'),(74,NULL,'sess_grdrw76rg21796498052615',10,'2026-12-09 13:14:14'),(75,5,'sess_grdrw76rg21796498052615',13,'2026-12-09 13:14:23'),(76,5,'sess_grdrw76rg21796498052615',13,'2026-12-09 13:14:23'),(77,5,'sess_grdrw76rg21796498052615',13,'2026-12-09 13:18:47'),(78,5,'sess_grdrw76rg21796498052615',13,'2026-12-09 13:18:47'),(79,8,'sess_sd5fcpsur81796399999495',7,'2026-12-09 14:44:30'),(80,8,'sess_sd5fcpsur81796399999495',7,'2026-12-09 14:44:30'),(81,8,'sess_sd5fcpsur81796399999495',13,'2026-12-09 14:48:07'),(82,8,'sess_sd5fcpsur81796399999495',13,'2026-12-09 14:48:07'),(83,8,'sess_grdrw76rg21796498052615',13,'2026-12-09 14:58:49'),(84,8,'sess_grdrw76rg21796498052615',13,'2026-12-09 14:58:49'),(85,NULL,'sess_grdrw76rg21796498052615',10,'2026-12-09 15:46:18'),(86,NULL,'sess_grdrw76rg21796498052615',10,'2026-12-09 15:46:18'),(87,NULL,'sess_grdrw76rg21796498052615',10,'2026-12-09 15:47:56'),(88,NULL,'sess_grdrw76rg21796498052615',10,'2026-12-09 15:47:57'),(89,8,'sess_grdrw76rg21796498052615',1,'2026-12-09 15:57:20'),(90,8,'sess_grdrw76rg21796498052615',1,'2026-12-09 15:57:20'),(91,8,'sess_grdrw76rg21796498052615',10,'2026-12-09 16:00:08'),(92,8,'sess_grdrw76rg21796498052615',10,'2026-12-09 16:00:08'),(93,8,'sess_grdrw76rg21796498052615',3,'2026-12-09 16:04:09'),(94,8,'sess_grdrw76rg21796498052615',3,'2026-12-09 16:04:09'),(95,NULL,'sess_grdrw76rg21796498052615',6,'2026-12-09 16:36:04'),(96,NULL,'sess_grdrw76rg21796498052615',6,'2026-12-09 16:36:04'),(97,8,'sess_grdrw76rg21796498052615',9,'2026-12-09 16:38:04'),(98,8,'sess_grdrw76rg21796498052615',9,'2026-12-09 16:38:04'),(99,8,'sess_grdrw76rg21796498052615',8,'2026-12-09 16:41:08'),(100,8,'sess_grdrw76rg21796498052615',8,'2026-12-09 16:41:08'),(101,8,'sess_grdrw76rg21796498052615',3,'2026-12-09 16:43:05'),(102,8,'sess_grdrw76rg21796498052615',3,'2026-12-09 16:43:05'),(103,8,'sess_grdrw76rg21796498052615',7,'2026-12-09 16:43:46'),(104,8,'sess_grdrw76rg21796498052615',7,'2026-12-09 16:43:47'),(107,8,'sess_grdrw76rg21796498052615',5,'2026-12-09 17:49:26'),(108,8,'sess_grdrw76rg21796498052615',5,'2026-12-09 17:49:26'),(109,8,'sess_grdrw76rg21796498052615',3,'2026-12-09 17:49:35'),(110,8,'sess_grdrw76rg21796498052615',3,'2026-12-09 17:49:35'),(111,NULL,'sess_6mew83w0cy1796819159258',1,'2026-12-09 18:01:19'),(112,NULL,'sess_6mew83w0cy1796819159258',1,'2026-12-09 18:01:19'),(113,NULL,'sess_6mew83w0cy1796819159258',1,'2026-12-09 18:01:24'),(114,NULL,'sess_6mew83w0cy1796819159258',1,'2026-12-09 18:01:25'),(115,8,'sess_grdrw76rg21796498052615',11,'2026-12-09 18:08:49'),(116,8,'sess_grdrw76rg21796498052615',11,'2026-12-09 18:08:49'),(119,5,'sess_zka9mdf5ai1796875827291',13,'2026-12-10 10:31:37'),(120,5,'sess_zka9mdf5ai1796875827291',13,'2026-12-10 10:31:37'),(121,5,'sess_zka9mdf5ai1796875827291',13,'2026-12-10 10:32:28'),(122,5,'sess_zka9mdf5ai1796875827291',13,'2026-12-10 10:32:28'),(123,5,'sess_zka9mdf5ai1796875827291',13,'2026-12-10 10:46:32'),(124,5,'sess_zka9mdf5ai1796875827291',13,'2026-12-10 10:46:32'),(125,5,'sess_075dcakejd1796820987431',11,'2026-12-10 11:18:40'),(126,5,'sess_075dcakejd1796820987431',11,'2026-12-10 11:18:40'),(127,5,'sess_075dcakejd1796820987431',8,'2026-12-10 11:22:41'),(128,5,'sess_075dcakejd1796820987431',8,'2026-12-10 11:22:41'),(131,5,'sess_jpcbk456sm1796889263013',11,'2026-12-10 13:29:06'),(132,5,'sess_jpcbk456sm1796889263013',11,'2026-12-10 13:29:07'),(137,NULL,'sess_zka9mdf5ai1796875827291',7,'2026-12-10 15:12:52'),(138,NULL,'sess_zka9mdf5ai1796875827291',7,'2026-12-10 15:12:52'),(139,12,'sess_zka9mdf5ai1796875827291',1,'2026-12-10 15:14:47'),(140,12,'sess_zka9mdf5ai1796875827291',1,'2026-12-10 15:14:47'),(141,5,'sess_zka9mdf5ai1796875827291',7,'2026-12-10 15:23:35'),(142,5,'sess_zka9mdf5ai1796875827291',7,'2026-12-10 15:23:35'),(143,5,'sess_zka9mdf5ai1796875827291',1,'2026-12-10 15:26:39'),(144,5,'sess_zka9mdf5ai1796875827291',1,'2026-12-10 15:26:39'),(145,5,'sess_zka9mdf5ai1796875827291',6,'2026-12-10 15:28:42'),(146,5,'sess_zka9mdf5ai1796875827291',6,'2026-12-10 15:28:42'),(147,5,'sess_zka9mdf5ai1796875827291',7,'2026-12-10 15:28:49'),(148,5,'sess_zka9mdf5ai1796875827291',7,'2026-12-10 15:28:50'),(149,5,'sess_zka9mdf5ai1796875827291',8,'2026-12-10 15:28:58'),(150,5,'sess_zka9mdf5ai1796875827291',8,'2026-12-10 15:28:58'),(151,5,'sess_zka9mdf5ai1796875827291',6,'2026-12-10 15:29:02'),(152,5,'sess_zka9mdf5ai1796875827291',6,'2026-12-10 15:29:02'),(153,NULL,'sess_ok54k9p3j21796883918867',1,'2026-12-10 15:38:16'),(154,NULL,'sess_ok54k9p3j21796883918867',1,'2026-12-10 15:38:17'),(155,NULL,'sess_ok54k9p3j21796883918867',1,'2026-12-10 15:40:51'),(156,NULL,'sess_ok54k9p3j21796883918867',1,'2026-12-10 15:40:51'),(161,NULL,'sess_zka9mdf5ai1796875827291',1,'2026-12-17 14:29:31'),(162,NULL,'sess_zka9mdf5ai1796875827291',1,'2026-12-17 14:29:31'),(163,5,'sess_afrxu2jb1v1797504530379',9,'2026-12-17 16:25:20'),(164,5,'sess_afrxu2jb1v1797504530379',9,'2026-12-17 16:25:21'),(165,4,'sess_0mtcwy01sr1797510774113',10,'2026-12-17 18:06:38'),(166,4,'sess_0mtcwy01sr1797510774113',10,'2026-12-17 18:06:38'),(167,4,'sess_0mtcwy01sr1797510774113',10,'2026-12-17 18:08:19'),(168,4,'sess_0mtcwy01sr1797510774113',10,'2026-12-17 18:08:19'),(169,NULL,'sess_l2nw003awt1797526797170',10,'2026-12-17 23:15:20'),(170,NULL,'sess_l2nw003awt1797526797170',10,'2026-12-17 23:15:20'),(171,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:20:36'),(172,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:20:36'),(173,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:22:34'),(174,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:22:34'),(175,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:24:13'),(176,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:24:13'),(177,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:25:55'),(178,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:25:55'),(179,NULL,'sess_l2nw003awt1797526797170',13,'2026-12-17 23:26:23'),(180,NULL,'sess_l2nw003awt1797526797170',13,'2026-12-17 23:26:23'),(181,NULL,'sess_l2nw003awt1797526797170',13,'2026-12-17 23:31:58'),(182,NULL,'sess_l2nw003awt1797526797170',13,'2026-12-17 23:31:58'),(185,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:32:47'),(186,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:32:47'),(187,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:33:04'),(188,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:33:04'),(189,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:33:41'),(190,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:33:41'),(191,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:39:02'),(192,NULL,'sess_l2nw003awt1797526797170',1,'2026-12-17 23:39:03'),(193,NULL,'sess_l2nw003awt1797526797170',23,'2026-12-17 23:44:31'),(194,NULL,'sess_l2nw003awt1797526797170',23,'2026-12-17 23:44:31'),(195,NULL,'sess_l2nw003awt1797526797170',25,'2026-12-17 23:45:01'),(196,NULL,'sess_l2nw003awt1797526797170',23,'2026-12-17 23:45:04'),(197,NULL,'sess_l2nw003awt1797526797170',23,'2026-12-17 23:47:57'),(198,NULL,'sess_l2nw003awt1797526797170',23,'2026-12-17 23:47:57'),(199,NULL,'sess_l2nw003awt1797526797170',11,'2026-12-17 23:48:02'),(200,NULL,'sess_l2nw003awt1797526797170',11,'2026-12-17 23:48:02'),(201,NULL,'sess_l2nw003awt1797526797170',11,'2026-12-17 23:49:54'),(202,NULL,'sess_l2nw003awt1797526797170',5,'2026-12-18 02:02:29'),(203,NULL,'sess_l2nw003awt1797526797170',5,'2026-12-18 02:02:29'),(204,NULL,'sess_jpcbk456sm1796889263013',10,'2026-12-18 10:04:22'),(205,NULL,'sess_jpcbk456sm1796889263013',10,'2026-12-18 10:04:22'),(206,NULL,'sess_ok54k9p3j21796883918867',26,'2026-12-18 10:16:13'),(207,NULL,'sess_ok54k9p3j21796883918867',26,'2026-12-18 10:16:13'),(208,NULL,'sess_ok54k9p3j21796883918867',7,'2026-12-18 10:27:01'),(209,NULL,'sess_ok54k9p3j21796883918867',7,'2026-12-18 10:27:01'),(210,NULL,'sess_ok54k9p3j21796883918867',1,'2026-12-18 10:27:45'),(211,NULL,'sess_ok54k9p3j21796883918867',1,'2026-12-18 10:27:45'),(212,4,'sess_ok54k9p3j21796883918867',1,'2026-12-18 10:36:46'),(213,4,'sess_ok54k9p3j21796883918867',1,'2026-12-18 10:36:46'),(214,4,'sess_ok54k9p3j21796883918867',1,'2026-12-18 10:38:21'),(215,4,'sess_ok54k9p3j21796883918867',1,'2026-12-18 10:38:21'),(216,4,'sess_ok54k9p3j21796883918867',27,'2026-12-18 10:40:24'),(217,4,'sess_ok54k9p3j21796883918867',27,'2026-12-18 10:40:24'),(218,NULL,'sess_ok54k9p3j21796883918867',27,'2026-12-18 11:46:23'),(219,NULL,'sess_ok54k9p3j21796883918867',27,'2026-12-18 11:46:23'),(220,1,'sess_0xnvemeubs1797606586692',5,'2026-12-18 20:49:14'),(221,1,'sess_0xnvemeubs1797606586692',5,'2026-12-18 20:49:14');
/*!40000 ALTER TABLE `recently_viewed` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `referrals`
--

DROP TABLE IF EXISTS `referrals`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `referrals` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `referrer_user_id` bigint NOT NULL,
  `referred_email` varchar(160) NOT NULL,
  `referral_code` varchar(30) NOT NULL,
  `reward_credited` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_ref_user` (`referrer_user_id`),
  CONSTRAINT `fk_ref_user` FOREIGN KEY (`referrer_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `referrals`
--

LOCK TABLES `referrals` WRITE;
/*!40000 ALTER TABLE `referrals` DISABLE KEYS */;
/*!40000 ALTER TABLE `referrals` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `return_refunds`
--

DROP TABLE IF EXISTS `return_refunds`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `return_refunds` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_item_id` bigint NOT NULL,
  `request_type` varchar(20) NOT NULL DEFAULT 'RETURN',
  `reason` varchar(500) NOT NULL,
  `photo_urls_json` text,
  `status` varchar(50) NOT NULL DEFAULT 'PENDING',
  `refund_amount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `refund_method` varchar(40) DEFAULT 'ORIGINAL_SOURCE',
  `admin_notes` varchar(500) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `return_quantity` int DEFAULT NULL,
  `gross_amount` decimal(12,2) DEFAULT NULL,
  `coupon_deduction` decimal(12,2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_rr_order_item` (`order_item_id`),
  CONSTRAINT `fk_rr_order_item` FOREIGN KEY (`order_item_id`) REFERENCES `order_items` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `return_refunds`
--

LOCK TABLES `return_refunds` WRITE;
/*!40000 ALTER TABLE `return_refunds` DISABLE KEYS */;
INSERT INTO `return_refunds` VALUES (1,6,'RETURN','Size / Fit issue',NULL,'REFUNDED',6499.00,'ORIGINAL_SOURCE',NULL,'2026-12-07 00:16:39','2026-12-07 00:17:33',NULL,NULL,NULL),(2,1,'RETURN','Damaged or defective item — there is damage, damage product received','[\"http://localhost:8080/uploads/returns/13a40133-d71.jpg\"]','REFUNDED',14999.00,'ORIGINAL_SOURCE',NULL,'2026-12-09 12:43:49','2026-12-09 16:49:57',NULL,NULL,NULL),(3,8,'RETURN','Damaged or defective item — damaged product received...','[\"http://localhost:8080/uploads/returns/f4f74480-d38.jpg\"]','REFUNDED',5999.00,'ORIGINAL_SOURCE',NULL,'2026-12-09 14:56:50','2026-12-09 16:52:39',NULL,NULL,NULL),(4,16,'RETURN','Colour / fabric mismatch — i didn\'t like the sareee','[\"http://localhost:8080/uploads/returns/3ae89f3f-7af.jpg\"]','REFUNDED',2499.00,'ORIGINAL_SOURCE',NULL,'2026-12-09 17:10:53','2026-12-09 17:14:12',NULL,NULL,NULL),(5,16,'RETURN','Other — good but not liked','[\"http://localhost:8080/uploads/returns/e3126bb7-3e6.jpg\"]','REFUNDED',2499.00,'ORIGINAL_SOURCE',NULL,'2026-12-09 17:27:06','2026-12-09 17:27:47',NULL,NULL,NULL),(6,18,'RETURN','Wrong item delivered — wrong item received','[\"http://localhost:8080/uploads/returns/801b2175-621.jpg\"]','APPROVED_REFUNDED_TO_STORE_CREDIT',11499.00,'STORE_CREDIT',NULL,'2026-12-09 17:48:42','2026-12-09 17:52:26',NULL,NULL,NULL),(7,19,'RETURN','Size / Fit issue',NULL,'APPROVED_REFUNDED_TO_SOURCE',2499.00,'ORIGINAL_SOURCE',NULL,'2026-12-09 17:51:26','2026-12-09 17:52:07',NULL,NULL,NULL),(8,20,'RETURN','Size / Fit issue',NULL,'APPROVED_REFUNDED_TO_SOURCE',999.00,'ORIGINAL_SOURCE',NULL,'2026-12-09 18:09:59','2026-12-09 18:10:16',NULL,NULL,NULL),(9,21,'RETURN','Size / Fit issue — size issue','[\"http://localhost:8080/uploads/returns/17f9be2f-7e0.jpg\"]','APPROVED_REFUNDED_TO_SOURCE',499.00,'ORIGINAL_SOURCE',NULL,'2026-12-10 10:56:21','2026-12-10 10:57:19',NULL,NULL,NULL),(10,22,'RETURN','Size / Fit issue',NULL,'APPROVED_REFUNDED_TO_SOURCE',999.00,'ORIGINAL_SOURCE',NULL,'2026-12-10 11:20:29','2026-12-10 11:21:16',NULL,NULL,NULL),(11,28,'RETURN','Size / Fit issue — didn\'t liked it.',NULL,'APPROVED_REFUNDED_TO_SOURCE',3999.00,'ORIGINAL_SOURCE',NULL,'2026-12-18 12:47:30','2026-12-18 13:10:34',NULL,NULL,NULL),(12,32,'RETURN','Size / Fit issue',NULL,'APPROVED_REFUNDED_TO_SOURCE',14999.00,'ORIGINAL_SOURCE',NULL,'2026-12-18 14:15:14','2026-12-18 14:16:10',1,14999.00,0.00),(13,34,'RETURN','Size / Fit issue',NULL,'APPROVED_REFUNDED_TO_SOURCE',1499.00,'ORIGINAL_SOURCE',NULL,'2026-12-18 14:16:27','2026-12-18 14:16:53',1,1499.00,0.00),(14,40,'RETURN','Size / Fit issue',NULL,'APPROVED_REFUNDED_TO_SOURCE',1599.00,'ORIGINAL_SOURCE',NULL,'2026-12-18 15:37:07','2026-12-18 16:07:34',1,1599.00,0.00),(15,47,'RETURN','Size / Fit issue',NULL,'APPROVED_REFUNDED_TO_SOURCE',1099.00,'ORIGINAL_SOURCE',NULL,'2026-12-18 15:54:53','2026-12-18 16:07:35',1,1599.00,500.00);
/*!40000 ALTER TABLE `return_refunds` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reviews`
--

DROP TABLE IF EXISTS `reviews`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reviews` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `rating` int NOT NULL,
  `title` varchar(160) DEFAULT NULL,
  `comment` text NOT NULL,
  `media_urls_json` text,
  `verified_buyer` tinyint(1) NOT NULL DEFAULT '1',
  `status` varchar(20) NOT NULL DEFAULT 'APPROVED',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_review_product` (`product_id`),
  KEY `fk_review_user` (`user_id`),
  CONSTRAINT `fk_review_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_review_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reviews`
--

LOCK TABLES `reviews` WRITE;
/*!40000 ALTER TABLE `reviews` DISABLE KEYS */;
INSERT INTO `reviews` VALUES (1,1,5,5,'Heirloom quality weave!','The crimson shade and pure gold zari border looked breathtaking at my sister\'s wedding.',NULL,1,'APPROVED','2026-12-04 21:32:38'),(2,6,5,5,'Fits like a dream','Ordered size M and opted for custom length. The zardozi work is very refined.',NULL,1,'APPROVED','2026-12-04 21:32:38');
/*!40000 ALTER TABLE `reviews` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sale_events`
--

DROP TABLE IF EXISTS `sale_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sale_events` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(160) NOT NULL,
  `slug` varchar(180) NOT NULL,
  `discount_percent` decimal(5,2) NOT NULL,
  `collection_slug` varchar(140) DEFAULT NULL,
  `starts_at` datetime NOT NULL,
  `ends_at` datetime NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sale_events`
--

LOCK TABLES `sale_events` WRITE;
/*!40000 ALTER TABLE `sale_events` DISABLE KEYS */;
/*!40000 ALTER TABLE `sale_events` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `serviceable_pincodes`
--

DROP TABLE IF EXISTS `serviceable_pincodes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `serviceable_pincodes` (
  `pincode` varchar(10) NOT NULL,
  `city` varchar(100) NOT NULL,
  `state` varchar(100) NOT NULL,
  `zone` varchar(30) NOT NULL DEFAULT 'NATIONAL',
  `cod_available` tinyint(1) NOT NULL DEFAULT '1',
  `estimated_days` int NOT NULL DEFAULT '4',
  `serviceable` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`pincode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `serviceable_pincodes`
--

LOCK TABLES `serviceable_pincodes` WRITE;
/*!40000 ALTER TABLE `serviceable_pincodes` DISABLE KEYS */;
INSERT INTO `serviceable_pincodes` VALUES ('110001','New Delhi','Delhi','NORTH',1,4,1),('302001','Jaipur','Rajasthan','NORTH',1,4,1),('400001','Mumbai','Maharashtra','WEST',1,3,1),('500001','Hyderabad','Telangana','SOUTH',1,3,1),('560001','Bengaluru','Karnataka','SOUTH',1,2,1),('560011','Bengaluru','Karnataka','SOUTH',1,2,1),('560038','Bengaluru','Karnataka','SOUTH',1,2,1),('600001','Chennai','Tamil Nadu','SOUTH',1,2,1),('700001','Kolkata','West Bengal','EAST',1,4,1),('795001','Imphal','Manipur','NORTH_EAST',0,7,1);
/*!40000 ALTER TABLE `serviceable_pincodes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shipments`
--

DROP TABLE IF EXISTS `shipments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shipments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `courier_name` varchar(80) NOT NULL,
  `tracking_number` varchar(100) DEFAULT NULL,
  `tracking_url` varchar(500) DEFAULT NULL,
  `label_url` varchar(500) DEFAULT NULL,
  `pickup_scheduled_at` datetime DEFAULT NULL,
  `status` varchar(40) NOT NULL DEFAULT 'PENDING',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_shipment_order` (`order_id`),
  CONSTRAINT `fk_shipment_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shipments`
--

LOCK TABLES `shipments` WRITE;
/*!40000 ALTER TABLE `shipments` DISABLE KEYS */;
INSERT INTO `shipments` VALUES (1,1,'Delhivery Express','VASEBD76E4BE2','https://www.delhivery.com/track/package/VASEBD76E4BE2','/api/orders/VAS-1796401143517-822/shipping-label','2026-12-05 11:00:22','SHIPPED','2026-12-04 22:24:22'),(2,2,'Delhivery Express','VAS5F7D89AEE1','https://www.delhivery.com/track/package/VAS5F7D89AEE1','/api/orders/VAS-1796403027208-612/shipping-label','2026-12-05 11:00:26','SHIPPED','2026-12-04 22:24:26'),(3,25,'Delhivery Express','VAS66565F2017','https://www.delhivery.com/track/package/VAS66565F2017','/api/orders/AHN-1797577821520-246/shipping-label','2026-12-19 11:00:31','SHIPPED','2026-12-18 12:46:31'),(4,26,'Delhivery Express','VAS2DCE8AE0B4','https://www.delhivery.com/track/package/VAS2DCE8AE0B4','/api/orders/AHN-1797581799791-328/shipping-label','2026-12-19 11:00:36','SHIPPED','2026-12-18 13:47:36');
/*!40000 ALTER TABLE `shipments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shipping_rules`
--

DROP TABLE IF EXISTS `shipping_rules`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shipping_rules` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(120) NOT NULL,
  `zone` varchar(30) NOT NULL DEFAULT 'ALL',
  `min_weight_grams` int NOT NULL DEFAULT '0',
  `max_weight_grams` int NOT NULL DEFAULT '50000',
  `min_order_value` decimal(10,2) NOT NULL DEFAULT '0.00',
  `shipping_fee` decimal(10,2) NOT NULL DEFAULT '99.00',
  `free_shipping_threshold` decimal(10,2) NOT NULL DEFAULT '1999.00',
  `active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shipping_rules`
--

LOCK TABLES `shipping_rules` WRITE;
/*!40000 ALTER TABLE `shipping_rules` DISABLE KEYS */;
INSERT INTO `shipping_rules` VALUES (1,'Standard National Shipping','ALL',0,50000,0.00,99.00,1999.00,1),(2,'South Zone Express','SOUTH',0,5000,0.00,69.00,1499.00,1);
/*!40000 ALTER TABLE `shipping_rules` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stitching_measurements`
--

DROP TABLE IF EXISTS `stitching_measurements`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stitching_measurements` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `profile_name` varchar(80) NOT NULL,
  `preferred_dress_size` varchar(20) DEFAULT NULL,
  `bust_inches` decimal(5,2) DEFAULT NULL,
  `waist_inches` decimal(5,2) DEFAULT NULL,
  `hip_inches` decimal(5,2) DEFAULT NULL,
  `shoulder_inches` decimal(5,2) DEFAULT NULL,
  `sleeve_length_inches` decimal(5,2) DEFAULT NULL,
  `blouse_length_inches` decimal(5,2) DEFAULT NULL,
  `dress_length_inches` decimal(5,2) DEFAULT NULL,
  `notes` varchar(500) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_measurement_user` (`user_id`),
  CONSTRAINT `fk_measurement_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stitching_measurements`
--

LOCK TABLES `stitching_measurements` WRITE;
/*!40000 ALTER TABLE `stitching_measurements` DISABLE KEYS */;
INSERT INTO `stitching_measurements` VALUES (2,5,'My Fit','M',38.00,32.00,40.00,NULL,NULL,NULL,NULL,NULL,'2026-12-18 10:08:53'),(4,5,'fittings','m',36.00,30.00,36.00,NULL,NULL,NULL,NULL,NULL,'2026-12-18 11:57:55');
/*!40000 ALTER TABLE `stitching_measurements` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock_alerts`
--

DROP TABLE IF EXISTS `stock_alerts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock_alerts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `variant_id` bigint NOT NULL,
  `email` varchar(160) NOT NULL,
  `user_id` bigint DEFAULT NULL,
  `notified` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_stock_alert_variant` (`variant_id`),
  CONSTRAINT `fk_stock_alert_variant` FOREIGN KEY (`variant_id`) REFERENCES `variants` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock_alerts`
--

LOCK TABLES `stock_alerts` WRITE;
/*!40000 ALTER TABLE `stock_alerts` DISABLE KEYS */;
/*!40000 ALTER TABLE `stock_alerts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock_reservations`
--

DROP TABLE IF EXISTS `stock_reservations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock_reservations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `variant_id` bigint NOT NULL,
  `cart_id` bigint DEFAULT NULL,
  `order_id` bigint DEFAULT NULL,
  `quantity` int NOT NULL,
  `expires_at` datetime NOT NULL,
  `released` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `fk_sr_variant` (`variant_id`),
  CONSTRAINT `fk_sr_variant` FOREIGN KEY (`variant_id`) REFERENCES `variants` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=51 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock_reservations`
--

LOCK TABLES `stock_reservations` WRITE;
/*!40000 ALTER TABLE `stock_reservations` DISABLE KEYS */;
INSERT INTO `stock_reservations` VALUES (1,1,3,1,1,'2026-12-04 22:04:04',1),(2,18,5,2,1,'2026-12-04 22:35:27',1),(3,19,10,3,1,'2026-12-06 01:01:29',1),(4,4,3,4,1,'2026-12-06 18:17:27',1),(5,19,3,5,1,'2026-12-07 00:30:08',1),(6,7,3,5,1,'2026-12-07 00:30:08',1),(7,7,5,6,1,'2026-12-09 11:50:10',1),(8,5,5,7,1,'2026-12-09 12:29:56',1),(9,5,5,8,1,'2026-12-09 12:32:15',1),(10,11,5,9,1,'2026-12-09 15:01:21',1),(11,18,5,10,1,'2026-12-09 16:10:55',1),(12,1,5,11,1,'2026-12-09 16:12:47',1),(13,18,5,12,1,'2026-12-09 16:16:00',1),(14,14,5,13,1,'2026-12-09 16:57:09',1),(15,14,5,14,1,'2026-12-09 16:57:39',1),(16,4,5,15,1,'2026-12-09 16:58:30',1),(17,11,5,16,1,'2026-12-09 16:59:28',1),(19,4,5,18,1,'2026-12-09 18:05:02',1),(20,19,5,19,1,'2026-12-09 18:24:13',1),(21,21,3,20,1,'2026-12-10 10:47:15',1),(22,19,3,21,1,'2026-12-10 11:34:06',1),(23,11,3,22,1,'2026-12-10 15:38:59',1),(24,1,3,23,1,'2026-12-10 15:41:57',1),(25,14,3,24,1,'2026-12-17 16:29:40',1),(26,26,68,25,1,'2026-12-18 12:55:22',1),(27,11,68,25,1,'2026-12-18 12:55:22',1),(28,25,68,25,1,'2026-12-18 12:55:22',1),(29,18,68,26,1,'2026-12-18 14:01:40',1),(30,4,68,26,1,'2026-12-18 14:01:40',1),(31,4,68,27,2,'2026-12-18 14:04:14',1),(32,1,68,28,1,'2026-12-18 14:29:21',1),(33,26,68,28,1,'2026-12-18 14:29:21',1),(34,27,68,28,1,'2026-12-18 14:29:21',1),(35,26,68,29,1,'2026-12-18 15:49:36',1),(36,27,68,29,1,'2026-12-18 15:49:36',1),(37,26,68,30,1,'2026-12-18 15:49:43',1),(38,27,68,30,1,'2026-12-18 15:49:43',1),(39,30,68,31,1,'2026-12-18 15:51:18',1),(40,29,68,31,1,'2026-12-18 15:51:18',1),(41,28,68,31,1,'2026-12-18 15:51:18',1),(42,30,68,32,1,'2026-12-18 15:53:32',1),(43,31,68,32,1,'2026-12-18 15:53:32',1),(44,26,68,33,1,'2026-12-18 15:54:43',1),(45,27,68,33,1,'2026-12-18 15:54:43',1),(46,31,68,33,1,'2026-12-18 15:54:43',1),(47,29,68,33,1,'2026-12-18 15:54:43',1),(48,21,71,34,1,'2026-12-18 16:21:23',1),(49,19,71,34,1,'2026-12-18 16:21:23',1),(50,11,71,34,1,'2026-12-18 16:21:23',1);
/*!40000 ALTER TABLE `stock_reservations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `support_tickets`
--

DROP TABLE IF EXISTS `support_tickets`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `support_tickets` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `ticket_number` varchar(40) NOT NULL,
  `user_id` bigint DEFAULT NULL,
  `order_number` varchar(40) DEFAULT NULL,
  `name` varchar(120) NOT NULL,
  `email` varchar(160) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `subject` varchar(200) NOT NULL,
  `message` text NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'OPEN',
  `admin_reply` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `ticket_number` (`ticket_number`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `support_tickets`
--

LOCK TABLES `support_tickets` WRITE;
/*!40000 ALTER TABLE `support_tickets` DISABLE KEYS */;
INSERT INTO `support_tickets` VALUES (1,'TKT-876846',8,'VAS-1796798695608-953','pavan','pavan1@gmail.com','','payment done but not reflected','payment done but not reflected','RESOLVED','','2026-12-09 12:34:37','2026-12-10 11:21:51');
/*!40000 ALTER TABLE `support_tickets` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(120) NOT NULL,
  `email` varchar(160) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `password_hash` varchar(255) DEFAULT NULL,
  `role` varchar(40) NOT NULL DEFAULT 'CUSTOMER',
  `status` varchar(30) NOT NULL DEFAULT 'PENDING_VERIFICATION',
  `email_verified` tinyint(1) NOT NULL DEFAULT '0',
  `phone_verified` tinyint(1) NOT NULL DEFAULT '0',
  `failed_login_attempts` int NOT NULL DEFAULT '0',
  `locked_until` datetime DEFAULT NULL,
  `marketing_opt_in` tinyint(1) NOT NULL DEFAULT '1',
  `two_factor_enabled` tinyint(1) NOT NULL DEFAULT '0',
  `social_provider` varchar(30) DEFAULT NULL,
  `social_provider_id` varchar(120) DEFAULT NULL,
  `anonymized` tinyint(1) NOT NULL DEFAULT '0',
  `last_login_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'Ananya Sharma (Owner)','owner@ahaancollection.com','9845000001','$2a$10$D1SawaA28aDk2uQuYxQ7t.K2.g2zZbmieNnZacjzxMUk2ViVOX6gm','OWNER','ACTIVE',1,1,0,NULL,1,0,NULL,NULL,0,'2026-12-18 20:40:05','2026-12-04 21:32:38','2026-12-18 20:40:05'),(2,'Meera Nair (Catalogue)','catalogue@ahaancollection.com','9845000002','$2a$10$D1SawaA28aDk2uQuYxQ7t.K2.g2zZbmieNnZacjzxMUk2ViVOX6gm','CATALOGUE_MANAGER','ACTIVE',1,1,0,NULL,1,0,NULL,NULL,0,'2026-12-18 11:50:16','2026-12-04 21:32:38','2026-12-18 11:50:16'),(3,'Rohan Verma (Orders)','orders@ahaancollection.com','9845000003','$2a$10$D1SawaA28aDk2uQuYxQ7t.K2.g2zZbmieNnZacjzxMUk2ViVOX6gm','ORDER_STAFF','ACTIVE',1,1,0,NULL,1,0,NULL,NULL,0,'2026-12-18 12:45:53','2026-12-04 21:32:38','2026-12-18 12:45:53'),(4,'Kavya Rao (Marketing)','marketing@ahaancollection.com','9845000004','$2a$10$D1SawaA28aDk2uQuYxQ7t.K2.g2zZbmieNnZacjzxMUk2ViVOX6gm','MARKETING_MANAGER','ACTIVE',1,1,0,NULL,1,0,NULL,NULL,0,'2026-12-18 10:35:51','2026-12-04 21:32:38','2026-12-18 10:35:51'),(5,'Priya Menon','priya@ahaancollection.com','9845011111','$2a$10$D1SawaA28aDk2uQuYxQ7t.K2.g2zZbmieNnZacjzxMUk2ViVOX6gm','CUSTOMER','ACTIVE',1,1,0,NULL,1,0,NULL,NULL,0,'2026-12-18 12:18:00','2026-12-04 21:32:38','2026-12-18 12:18:00'),(6,'pavan','pavan@gmail.com',NULL,'$2a$10$Zon9XfvxTobkMh4slYbo5eMHl.ZZisnMLp3Lp3xTs0WX/3N4Qrp2e','CUSTOMER','ACTIVE',0,0,0,NULL,1,0,NULL,NULL,0,NULL,'2026-12-04 22:07:22','2026-12-10 09:55:27'),(7,'Deleted User #7','deleted_7@anonymized.local',NULL,NULL,'CUSTOMER','DELETED',0,1,0,NULL,0,0,NULL,NULL,1,'2026-12-18 10:15:47','2026-12-04 22:08:26','2026-12-18 10:15:54'),(8,'pavan','pavan1@gmail.com',NULL,'$2a$10$2ZyOqABkofbshx8oRldDKeGBWACD.MtlYj2iuaQcriRSPoslzJbDS','CUSTOMER','ACTIVE',1,0,0,NULL,1,0,NULL,NULL,0,'2026-12-09 17:50:56','2026-12-04 22:09:17','2026-12-09 17:50:56'),(9,'Kosuri Govardhana Rao','govardhankosuri@gmail.com','9652368186','$2a$10$l7qA7F4Tu31klMCVxi0w0eEoz8p58ucbXy7x0ko0TcuWOQUdnEnke','CUSTOMER','ACTIVE',0,1,0,NULL,1,0,NULL,NULL,0,'2026-12-09 12:25:36','2026-12-09 12:22:47','2026-12-09 12:25:36'),(10,'kumar','kumar@gm.com',NULL,'$2a$10$sknp9T..sG5c/tkhbd8E.uGDp79CRv2MbbIb06qV9BfYeF3VQmNMO','CUSTOMER','ACTIVE',1,0,0,NULL,1,0,NULL,NULL,0,NULL,'2026-12-10 11:25:03','2026-12-10 11:25:12'),(11,'guest.social','guest.social@gmail.com',NULL,NULL,'CUSTOMER','ACTIVE',1,0,0,NULL,1,0,'GOOGLE','GOOGLE-1796882134077',0,'2026-12-10 11:25:34','2026-12-10 11:25:34','2026-12-10 11:25:34'),(12,'Ahaan Collection Guest',NULL,'9090909091',NULL,'CUSTOMER','ACTIVE',0,1,0,NULL,1,0,NULL,NULL,0,'2026-12-18 10:13:59','2026-12-10 15:14:07','2026-12-18 10:13:59'),(13,'Ahaan Collection Guest',NULL,'8989898989',NULL,'CUSTOMER','ACTIVE',0,1,0,NULL,1,0,NULL,NULL,0,'2026-12-18 10:15:01','2026-12-18 10:15:01','2026-12-18 10:15:01'),(14,'Deleted User #14','deleted_14@anonymized.local',NULL,NULL,'CUSTOMER','DELETED',1,0,0,NULL,0,0,'GOOGLE','google-guest.google@gmail.com',1,'2026-12-18 10:16:27','2026-12-18 10:16:27','2026-12-18 10:16:37'),(15,'mr.kumari','kumari@gmail.com',NULL,'$2a$10$2ouMMVn1evKziZFDcXMWkeRBvc6E8lwX.mMdn5N5ddO016Owzy2Ma','CUSTOMER','ACTIVE',1,0,0,NULL,1,0,NULL,NULL,0,'2026-12-18 15:33:39','2026-12-18 12:37:33','2026-12-18 15:33:39'),(16,'swathy','swathy@gmail.com',NULL,'$2a$10$S29gTNu68wcnbq6oD3ZB6.wU/xxD13.AzyqnfmMISuIDbqvgz/gSu','CUSTOMER','ACTIVE',1,0,0,NULL,1,0,NULL,NULL,0,'2026-12-18 16:04:00','2026-12-18 14:46:24','2026-12-18 16:04:00'),(17,'rakhi','rakhi@gmail.com',NULL,'$2a$10$l..t2/WHn6TYfG3oSEDcSuytib6s0vZoGoAaoOAgEgg3U6seishj.','CUSTOMER','ACTIVE',1,0,0,NULL,1,0,NULL,NULL,0,NULL,'2026-12-18 18:15:09','2026-12-18 18:15:21');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `variants`
--

DROP TABLE IF EXISTS `variants`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `variants` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `sku` varchar(80) NOT NULL,
  `size` varchar(30) NOT NULL DEFAULT 'FREE_SIZE',
  `colour` varchar(60) NOT NULL,
  `colour_hex` varchar(16) DEFAULT NULL,
  `price` decimal(10,2) NOT NULL,
  `stock` int NOT NULL DEFAULT '0',
  `reserved_stock` int NOT NULL DEFAULT '0',
  `weight_grams` int NOT NULL DEFAULT '450',
  `active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `sku` (`sku`),
  KEY `fk_variant_product` (`product_id`),
  CONSTRAINT `fk_variant_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `variants`
--

LOCK TABLES `variants` WRITE;
/*!40000 ALTER TABLE `variants` DISABLE KEYS */;
INSERT INTO `variants` VALUES (1,1,'VAS-KAN-RED-FS','FREE_SIZE','Crimson Red','#9B1B30',14999.00,9,0,680,1),(2,1,'VAS-KAN-MAR-FS','FREE_SIZE','Maroon Gold','#6A1220',15499.00,9,0,680,1),(3,2,'VAS-BAN-EMR-FS','FREE_SIZE','Emerald Green','#145A32',11499.00,6,0,620,1),(4,3,'VAS-COT-IVR-FS','FREE_SIZE','Ivory Indigo','#F7F3E9',2499.00,17,0,380,1),(5,4,'VAS-GEO-BLS-FS','FREE_SIZE','Blush Rose','#E6B8B7',5999.00,9,0,480,1),(6,5,'VAS-CHF-SAP-FS','FREE_SIZE','Midnight Sapphire','#1A2B5C',3899.00,0,0,390,1),(7,6,'VAS-ANA-CHM-S','S','Champagne Gold','#DFC9A6',6499.00,9,0,720,1),(8,6,'VAS-ANA-CHM-M','M','Champagne Gold','#DFC9A6',6499.00,7,0,720,1),(9,6,'VAS-ANA-CHM-L','L','Champagne Gold','#DFC9A6',6499.00,5,0,720,1),(10,6,'VAS-ANA-CHM-XL','XL','Champagne Gold','#DFC9A6',6499.00,2,0,720,1),(11,7,'VAS-KUR-IND-S','S','Indigo','#243B6B',1399.00,9,0,280,1),(12,7,'VAS-KUR-IND-M','M','Indigo','#243B6B',1399.00,15,0,280,1),(13,7,'VAS-KUR-IND-L','L','Indigo','#243B6B',1399.00,9,0,280,1),(14,8,'VAS-GWN-WIN-S','S','Wine','#5C162E',9999.00,1,0,950,1),(15,8,'VAS-GWN-WIN-M','M','Wine','#5C162E',9999.00,4,0,950,1),(16,9,'VAS-WST-SAG-S','S','Sage Green','#87A98B',2799.00,10,0,350,1),(17,9,'VAS-WST-SAG-M','M','Sage Green','#87A98B',2799.00,11,0,350,1),(18,10,'VAS-DES-RUB-FS','FREE_SIZE','Ruby Red','#A6192E',8499.00,3,0,590,1),(19,11,'VAS-826726','FREE_SIZE','blue',NULL,999.00,14,0,450,1),(21,13,'VAS-599583','FREE_SIZE','Classic',NULL,499.00,24,0,450,1),(23,15,'VAS-264177','FREE_SIZE','Classic',NULL,9999.00,10,0,450,1),(24,16,'VAS-841936','FREE_SIZE','Classic',NULL,5999.00,10,0,450,1),(25,22,'VAS-517328','FREE_SIZE','Classic',NULL,3999.00,10,0,450,1),(26,23,'VAS-505515','FREE_SIZE','Classic',NULL,1399.00,6,0,450,1),(27,24,'VAS-009008','FREE_SIZE','Classic',NULL,1499.00,8,0,450,1),(28,25,'VAS-037281','FREE_SIZE','Classic',NULL,1699.00,9,0,450,1),(29,26,'VAS-074837','FREE_SIZE','Classic',NULL,1599.00,10,0,450,1),(30,27,'VAS-105290','FREE_SIZE','Classic',NULL,1399.00,8,0,450,1),(31,30,'VAS-242533','FREE_SIZE','Classic',NULL,1899.00,8,0,450,1);
/*!40000 ALTER TABLE `variants` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wishlists`
--

DROP TABLE IF EXISTS `wishlists`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wishlists` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `added_price` decimal(10,2) NOT NULL,
  `notify_price_drop` tinyint(1) NOT NULL DEFAULT '1',
  `notify_back_in_stock` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wishlist_user_product` (`user_id`,`product_id`),
  KEY `fk_wishlist_product` (`product_id`),
  CONSTRAINT `fk_wishlist_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_wishlist_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wishlists`
--

LOCK TABLES `wishlists` WRITE;
/*!40000 ALTER TABLE `wishlists` DISABLE KEYS */;
INSERT INTO `wishlists` VALUES (1,5,4,5999.00,1,1,'2026-12-06 17:49:54'),(4,5,7,1399.00,1,1,'2026-12-09 10:41:54'),(5,5,10,8499.00,1,1,'2026-12-09 10:42:02'),(6,5,6,6499.00,1,1,'2026-12-09 10:42:05'),(10,9,7,1399.00,1,1,'2026-12-09 12:26:02'),(11,9,11,999.00,1,1,'2026-12-09 12:27:40');
/*!40000 ALTER TABLE `wishlists` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'ahaan_collection'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-18 21:02:58
