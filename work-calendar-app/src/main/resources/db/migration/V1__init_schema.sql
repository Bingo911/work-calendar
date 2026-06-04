-- holiday_cn 数据库初始化脚本

CREATE DATABASE IF NOT EXISTS `work-calendar` DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;
USE `work-calendar`;

-- 年度抓取状态
CREATE TABLE IF NOT EXISTS holiday_year (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    year          INT          NOT NULL,
    fetch_status  VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SUCCESS/FAILED',
    fetch_time    DATETIME     NULL     COMMENT '最近成功抓取时间',
    error_message VARCHAR(500) NULL,
    gmt_create    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    gmt_modified  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_year (year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='年度节假日抓取状态';

-- 公文URL记录
CREATE TABLE IF NOT EXISTS paper_url (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    year          INT          NOT NULL,
    url           VARCHAR(500) NOT NULL,
    is_pre_parsed TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '1=预解析,无需爬取HTML',
    gmt_create    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    gmt_modified  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_year_url (year, url)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='国务院公文URL';

-- 节假日明细
CREATE TABLE IF NOT EXISTS holiday_day (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    year          INT          NOT NULL COMMENT '冗余字段,便于按年查询',
    holiday_name  VARCHAR(100) NOT NULL COMMENT '节日名称',
    holiday_date  DATE         NOT NULL COMMENT '日期',
    is_off_day    TINYINT(1)   NOT NULL COMMENT '1=休息日 0=补班',
    source_url    VARCHAR(500) NULL     COMMENT '来源公文URL',
    gmt_create    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    gmt_modified  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_date_name (holiday_date, holiday_name),
    KEY idx_year (year),
    KEY idx_date (holiday_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='节假日明细';

-- 抓取日志
CREATE TABLE IF NOT EXISTS fetch_log (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    year          INT          NOT NULL,
    paper_url     VARCHAR(500) NULL,
    action        VARCHAR(50)  NOT NULL COMMENT 'SEARCH/FETCH/PARSE/SAVE',
    status        VARCHAR(20)  NOT NULL COMMENT 'SUCCESS/FAILED',
    message       TEXT         NULL,
    duration_ms   INT          NULL,
    gmt_create    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_year (year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抓取日志';
