-- MySQL dump 10.13  Distrib 8.4.13, for Linux (x86_64)
--
-- Host: localhost    Database: eventoitch_db
-- ------------------------------------------------------
-- Server version	8.4.13-0ubuntu0.26.04.1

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
-- Current Database: `eventoitch_db`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `eventoitch_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `eventoitch_db`;

--
-- Table structure for table `agenda`
--

DROP TABLE IF EXISTS `agenda`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `agenda` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estado_disponibilidad` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `fecha` date DEFAULT NULL,
  `hora_fin` time DEFAULT NULL,
  `hora_inicio` time DEFAULT NULL,
  `id_espacio` int DEFAULT NULL,
  `id_evento` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK8oi6kon0bcu0ehoooxs3the0h` (`id_espacio`),
  KEY `FKkmibjgo1ctrbwrlovgsmrtmi0` (`id_evento`),
  CONSTRAINT `FK8oi6kon0bcu0ehoooxs3the0h` FOREIGN KEY (`id_espacio`) REFERENCES `espacio` (`id`),
  CONSTRAINT `FKkmibjgo1ctrbwrlovgsmrtmi0` FOREIGN KEY (`id_evento`) REFERENCES `evento` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `asistencia`
--

DROP TABLE IF EXISTS `asistencia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `asistencia` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estatus` int DEFAULT NULL,
  `fecha_asistencia` date DEFAULT NULL,
  `fecha_hora_ingreso` datetime(6) DEFAULT NULL,
  `metodo_registro` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `presente` bit(1) DEFAULT NULL,
  `id_inscripcion` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKp27knv2vibtam8sjxh7gfqugp` (`id_inscripcion`),
  CONSTRAINT `FKp27knv2vibtam8sjxh7gfqugp` FOREIGN KEY (`id_inscripcion`) REFERENCES `inscripcion` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `autenticacion`
--

DROP TABLE IF EXISTS `autenticacion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `autenticacion` (
  `id` int NOT NULL AUTO_INCREMENT,
  `password_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `rol` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ultimo_acceso` datetime(6) DEFAULT NULL,
  `username` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_tipo_usuario` int NOT NULL,
  `id_usuario` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK84n6rgwrm0iog1d8scdkgxtiw` (`username`),
  UNIQUE KEY `UKkvj0k31911r7uybq6mfu7111p` (`id_usuario`),
  KEY `FKsbulnbcye9tmih8ob23me04kr` (`id_tipo_usuario`),
  CONSTRAINT `FKn2vjh977t4pu5b3xurrxsl59j` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id`),
  CONSTRAINT `FKsbulnbcye9tmih8ob23me04kr` FOREIGN KEY (`id_tipo_usuario`) REFERENCES `tipo_usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `categoria`
--

DROP TABLE IF EXISTS `categoria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categoria` (
  `id` int NOT NULL AUTO_INCREMENT,
  `color_identificador` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `descripcion` text COLLATE utf8mb4_unicode_ci,
  `estado` int DEFAULT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK35t4wyxqrevf09uwx9e9p6o75` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `clima`
--

DROP TABLE IF EXISTS `clima`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `clima` (
  `id` int NOT NULL AUTO_INCREMENT,
  `alerta_riesgo` bit(1) DEFAULT NULL,
  `ciudad` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `condicion_climatica` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `fecha_consulta` datetime(6) DEFAULT NULL,
  `latitud` double DEFAULT NULL,
  `longitud` double DEFAULT NULL,
  `probabilidad_lluvia` double DEFAULT NULL,
  `temperatura` double DEFAULT NULL,
  `velocidad_viento` double DEFAULT NULL,
  `id_evento` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK6iia42adily3a7vaevmxaosd5` (`id_evento`),
  CONSTRAINT `FK6iia42adily3a7vaevmxaosd5` FOREIGN KEY (`id_evento`) REFERENCES `evento` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `codigo_qr`
--

DROP TABLE IF EXISTS `codigo_qr`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `codigo_qr` (
  `id` int NOT NULL AUTO_INCREMENT,
  `codigo_hash` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `fecha_expiracion` datetime(6) DEFAULT NULL,
  `fecha_generacion` datetime(6) DEFAULT NULL,
  `fue_usado` bit(1) DEFAULT NULL,
  `qr_imagen_base64_url` text COLLATE utf8mb4_unicode_ci,
  `token_codigo` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_inscripcion` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKexl3h8fr3bro1gpdbebn7x15c` (`token_codigo`),
  UNIQUE KEY `UK450kljkxnhky8ximtqq4utsa1` (`id_inscripcion`),
  CONSTRAINT `FK8ijey0ig01sw0d9i88ujshv49` FOREIGN KEY (`id_inscripcion`) REFERENCES `inscripcion` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `constancia`
--

DROP TABLE IF EXISTS `constancia`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `constancia` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estado` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `fecha_emision` datetime(6) DEFAULT NULL,
  `folio` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `folio_unico` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `plantilla_usada` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `url_documentopdf` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_asistencia` int DEFAULT NULL,
  `id_estudiante` int DEFAULT NULL,
  `id_evento` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK1wm5xqbyat9emykvf0djpy4bq` (`folio`),
  UNIQUE KEY `UKenpyb5uaohj5xe0vi9vtffbjt` (`id_asistencia`),
  KEY `FKf9suxpmhuq025jao3qvfacc4v` (`id_estudiante`),
  KEY `FK72xbyjh3dhp7h03e88o0sey78` (`id_evento`),
  CONSTRAINT `FK6dje9df5e7tlwuhe3wdivqwp3` FOREIGN KEY (`id_asistencia`) REFERENCES `asistencia` (`id`),
  CONSTRAINT `FK72xbyjh3dhp7h03e88o0sey78` FOREIGN KEY (`id_evento`) REFERENCES `evento` (`id`),
  CONSTRAINT `FKf9suxpmhuq025jao3qvfacc4v` FOREIGN KEY (`id_estudiante`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `dia_excepcion`
--

DROP TABLE IF EXISTS `dia_excepcion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dia_excepcion` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estatus` int DEFAULT NULL,
  `fecha` date NOT NULL,
  `motivo` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK9b8rbldk5woljhyv8aichx1so` (`fecha`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `espacio`
--

DROP TABLE IF EXISTS `espacio`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `espacio` (
  `id` int NOT NULL AUTO_INCREMENT,
  `capacidad` int DEFAULT NULL,
  `es_al_aire_libre` bit(1) DEFAULT NULL,
  `estado` int DEFAULT NULL,
  `estado_disponibilidad` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `foto_lugar` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tipo` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ubicacion_fisica` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKqe903mg4kdc9wq0vdvrr81bye` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `evento`
--

DROP TABLE IF EXISTS `evento`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `evento` (
  `id` int NOT NULL AUTO_INCREMENT,
  `cupo_maximo` int DEFAULT NULL,
  `descripcion` text COLLATE utf8mb4_unicode_ci,
  `es_al_aire_libre` bit(1) DEFAULT NULL,
  `estado` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `porcentaje_asistencia_minimo` int DEFAULT NULL,
  `titulo` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_categoria` int DEFAULT NULL,
  `id_espacio` int DEFAULT NULL,
  `id_organizador` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK4rhgne35xsodol2ujkgtf2c1t` (`id_categoria`),
  KEY `FK5ayd2shxswewfw8cuedjfd27p` (`id_espacio`),
  KEY `FKdasw0n3wa3xj64lkafj8rsmtr` (`id_organizador`),
  CONSTRAINT `FK4rhgne35xsodol2ujkgtf2c1t` FOREIGN KEY (`id_categoria`) REFERENCES `categoria` (`id`),
  CONSTRAINT `FK5ayd2shxswewfw8cuedjfd27p` FOREIGN KEY (`id_espacio`) REFERENCES `espacio` (`id`),
  CONSTRAINT `FKdasw0n3wa3xj64lkafj8rsmtr` FOREIGN KEY (`id_organizador`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `inscripcion`
--

DROP TABLE IF EXISTS `inscripcion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inscripcion` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estado` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estatus` int DEFAULT NULL,
  `fecha_inscripcion` datetime(6) DEFAULT NULL,
  `id_estudiante` int DEFAULT NULL,
  `id_evento` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKrilsua8u9rqnmpcioq6eektq5` (`id_estudiante`),
  KEY `FKbf7v1j0isjqprksmhkh7g06v6` (`id_evento`),
  CONSTRAINT `FKbf7v1j0isjqprksmhkh7g06v6` FOREIGN KEY (`id_evento`) REFERENCES `evento` (`id`),
  CONSTRAINT `FKrilsua8u9rqnmpcioq6eektq5` FOREIGN KEY (`id_estudiante`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notificacion`
--

DROP TABLE IF EXISTS `notificacion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notificacion` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estatus` int DEFAULT NULL,
  `fecha_envio` datetime(6) DEFAULT NULL,
  `leido` bit(1) DEFAULT NULL,
  `mensaje` text COLLATE utf8mb4_unicode_ci,
  `tipo` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `titulo` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_usuario` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKcl7wnfwly3cree0u7ghsy10tu` (`id_usuario`),
  CONSTRAINT `FKcl7wnfwly3cree0u7ghsy10tu` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `reporte`
--

DROP TABLE IF EXISTS `reporte`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reporte` (
  `id` int NOT NULL AUTO_INCREMENT,
  `datos_resumen` text COLLATE utf8mb4_unicode_ci,
  `estatus` int DEFAULT NULL,
  `fecha_generacion` datetime(6) DEFAULT NULL,
  `parametros_filtro` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tipo_reporte` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tipo_usuario`
--

DROP TABLE IF EXISTS `tipo_usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tipo_usuario` (
  `id` int NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado` int DEFAULT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6l2he8oq68541b8nx64khjbjv` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id` int NOT NULL AUTO_INCREMENT,
  `apellidos` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estado` int DEFAULT NULL,
  `fotografia` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `numero_control` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `telefono` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tipo_usuario` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK5171l57faosmj8myawaucatdw` (`email`),
  UNIQUE KEY `UKdg3o0vwxs4567fa12uq3bwc3c` (`numero_control`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-13 19:17:07
