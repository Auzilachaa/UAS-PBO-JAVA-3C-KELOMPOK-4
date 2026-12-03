-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 03, 2026 at 07:56 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `gymfit`
--
CREATE DATABASE IF NOT EXISTS `gymfit` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `gymfit`;

-- --------------------------------------------------------

--
-- Table structure for table `member`
--

DROP TABLE IF EXISTS `member`;
CREATE TABLE `member` (
  `id_member` varchar(10) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `nomor_hp` varchar(20) NOT NULL,
  `jenis_member` enum('Regular','VIP') NOT NULL,
  `biaya_paket` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `member`
--

INSERT INTO `member` (`id_member`, `nama`, `nomor_hp`, `jenis_member`, `biaya_paket`) VALUES
('MBR011', 'zila', '08776655443321', 'VIP', 250000),
('MBR012', 'rara', '009988776655', 'VIP', 250000),
('MBR013', 'ai', '081233145678', 'VIP', 250000),
('MBR014', 'nadia', '0987665447', 'Regular', 150000),
('MBR015', 'imel', '085133052875', 'Regular', 150000),
('MBR016', 'Admin', '08123456789', 'VIP', 250000);

-- --------------------------------------------------------

--
-- Table structure for table `pembayaran`
--

DROP TABLE IF EXISTS `pembayaran`;
CREATE TABLE `pembayaran` (
  `id_pembayaran` varchar(10) NOT NULL,
  `id_member` varchar(10) NOT NULL,
  `nama_member` varchar(100) NOT NULL,
  `jenis_member` varchar(20) NOT NULL,
  `jenis_transaksi` varchar(20) NOT NULL,
  `metode` varchar(20) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `tanggal` date NOT NULL,
  `jam` time NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `pembayaran`
--

INSERT INTO `pembayaran` (`id_pembayaran`, `id_member`, `nama_member`, `jenis_member`, `jenis_transaksi`, `metode`, `jumlah`, `tanggal`, `jam`) VALUES
('PAY001', 'MBR010', 'intan', 'Regular', 'Pendaftaran', 'Tunai', 150000, '2026-11-24', '15:22:34'),
('PAY002', 'MBR011', 'zila', 'VIP', 'Pendaftaran', 'QRIS', 250000, '2026-11-24', '15:31:46'),
('PAY003', 'MBR010', 'intan', 'VIP', 'Upgrade Paket', 'Tunai', 100000, '2026-11-24', '15:33:06'),
('PAY004', 'MBR012', 'rara', 'VIP', 'Pendaftaran', 'Tunai', 250000, '2026-11-24', '16:23:29'),
('PAY005', 'MBR013', 'ai', 'VIP', 'Pendaftaran', 'Tunai', 250000, '2026-11-25', '18:43:00'),
('PAY006', 'MBR014', 'nadia', 'Regular', 'Pendaftaran', 'QRIS', 150000, '2026-11-25', '19:05:05'),
('PAY007', 'MBR015', 'imel', 'Regular', 'Pendaftaran', 'Tunai', 150000, '2026-11-25', '21:21:12'),
('PAY008', 'MBR016', 'Admin', 'VIP', 'Pendaftaran', 'Tunai', 250000, '2026-11-26', '14:46:07');

-- --------------------------------------------------------

--
-- Table structure for table `presensi`
--

DROP TABLE IF EXISTS `presensi`;
CREATE TABLE `presensi` (
  `id_presensi` int(11) NOT NULL,
  `id_member` varchar(10) NOT NULL,
  `tanggal` date NOT NULL,
  `jam` time NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `presensi`
--

INSERT INTO `presensi` (`id_presensi`, `id_member`, `tanggal`, `jam`) VALUES
(7, 'MBR011', '2026-11-26', '14:46:00');

-- --------------------------------------------------------

--
-- Table structure for table `reservasi`
--

DROP TABLE IF EXISTS `reservasi`;
CREATE TABLE `reservasi` (
  `id_reservasi` varchar(10) NOT NULL,
  `id_member` varchar(10) NOT NULL,
  `id_trainer` varchar(10) NOT NULL,
  `tanggal` date NOT NULL,
  `jam` time NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `trainer`
--

DROP TABLE IF EXISTS `trainer`;
CREATE TABLE `trainer` (
  `id_trainer` varchar(10) NOT NULL,
  `nama` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `trainer`
--

INSERT INTO `trainer` (`id_trainer`, `nama`) VALUES
('TR001', 'Andi'),
('TR002', 'Budi'),
('TR003', 'Agung'),
('TR004', 'Citra');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `member`
--
ALTER TABLE `member`
  ADD PRIMARY KEY (`id_member`);

--
-- Indexes for table `pembayaran`
--
ALTER TABLE `pembayaran`
  ADD PRIMARY KEY (`id_pembayaran`);

--
-- Indexes for table `presensi`
--
ALTER TABLE `presensi`
  ADD PRIMARY KEY (`id_presensi`),
  ADD KEY `fk_prs_member` (`id_member`);

--
-- Indexes for table `reservasi`
--
ALTER TABLE `reservasi`
  ADD PRIMARY KEY (`id_reservasi`),
  ADD UNIQUE KEY `uq_jadwal` (`id_trainer`,`tanggal`,`jam`),
  ADD KEY `fk_rsv_member` (`id_member`);

--
-- Indexes for table `trainer`
--
ALTER TABLE `trainer`
  ADD PRIMARY KEY (`id_trainer`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `presensi`
--
ALTER TABLE `presensi`
  MODIFY `id_presensi` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `presensi`
--
ALTER TABLE `presensi`
  ADD CONSTRAINT `fk_prs_member` FOREIGN KEY (`id_member`) REFERENCES `member` (`id_member`) ON DELETE CASCADE;

--
-- Constraints for table `reservasi`
--
ALTER TABLE `reservasi`
  ADD CONSTRAINT `fk_rsv_member` FOREIGN KEY (`id_member`) REFERENCES `member` (`id_member`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_rsv_trainer` FOREIGN KEY (`id_trainer`) REFERENCES `trainer` (`id_trainer`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
