-- CampusOS | Database setup (MySQL 8.0)
-- Structure only: no real records, password hashes, or credentials.
-- Safe to rerun: existing tables and rows are not dropped or replaced.
-- Does not alter the structure of tables that already exist.

CREATE DATABASE IF NOT EXISTS `studentmanagmentsystemuniversity`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `studentmanagmentsystemuniversity`;

CREATE TABLE IF NOT EXISTS `addmin` (
  `id` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `students` (
  `StudentId` varchar(20) NOT NULL,
  `Password` varchar(100) DEFAULT NULL,
  `Name` varchar(100) DEFAULT NULL,
  `FirstName` varchar(100) DEFAULT NULL,
  `LastName` varchar(100) DEFAULT NULL,
  `Sex` varchar(20) DEFAULT NULL,
  `BirthDay` date DEFAULT NULL,
  `PhoneNumber` varchar(20) DEFAULT NULL,
  `Address` varchar(255) DEFAULT NULL,
  `Email` varchar(150) DEFAULT NULL,
  PRIMARY KEY (`StudentId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `course` (
  `CourseCode` varchar(50) NOT NULL,
  `CourseName` varchar(150) NOT NULL,
  `Lecture` varchar(150) DEFAULT NULL,
  `Hours` int DEFAULT NULL,
  PRIMARY KEY (`CourseCode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `enrollments` (
  `StudentId` varchar(20) NOT NULL,
  `CourseCode` varchar(50) NOT NULL,
  `EnrolledAt` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`StudentId`,`CourseCode`),
  KEY `CourseCode` (`CourseCode`),
  CONSTRAINT `enrollments_ibfk_1` FOREIGN KEY (`StudentId`) REFERENCES `students` (`StudentId`),
  CONSTRAINT `enrollments_ibfk_2` FOREIGN KEY (`CourseCode`) REFERENCES `course` (`CourseCode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

