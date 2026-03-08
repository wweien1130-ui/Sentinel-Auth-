package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo.DTO.SystemDTO.BackUpDTO.BackUpMagageDTO;
import com.example.demo.DTO.SystemDTO.BackUpDTO.BackUpSettingDTO;
import com.example.demo.DTO.SystemDTO.SystemBasicDTO.EmailSettingsDTO;
import com.example.demo.DTO.SystemDTO.SystemBasicDTO.StorageSettingsDTO;
import com.example.demo.DTO.SystemDTO.SystemBasicDTO.SystemBasicDTO;
import com.example.demo.DTO.SystemDTO.SystemBasicDTO.SystemInfoDTO;
import com.example.demo.DTO.SystemDTO.SystemLogDTO.LogSearchDTO;
import com.example.demo.Entity.Admin;
import com.example.demo.Entity.BackupRecords;
import com.example.demo.Entity.SystemLogs;
import com.example.demo.Entity.SystemSettings;
import com.example.demo.Mapper.BackupRecordsMapper;
import com.example.demo.Mapper.SystemSettingsMapper;
import com.example.demo.Mapper.systemLogsMapper;
import com.example.demo.Service.AdminService;
import com.example.demo.Service.ISystemSettingsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.exception.BussinessException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.io.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * <p>
 * 系统设置表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-03-07
 */
@Service
@Slf4j
public class SystemSettingsServiceImpl extends ServiceImpl<SystemSettingsMapper, SystemSettings> implements ISystemSettingsService {

    @Autowired
    private BackupRecordsMapper backupRecordsMapper;
    
    @Autowired
    private DataSource dataSource;
    @Autowired
    private SystemSettingsMapper systemSettingsMapper;
    @Autowired
    private systemLogsMapper systemLogsMapper;
    @Autowired
    private AdminService adminService;





    /**
     * 基础设置
     * **/

    /**
     * 获取基础设置
     * **/
    @Override
    public SystemBasicDTO getBasicSettings() {
        try {
            LambdaQueryWrapper<SystemSettings> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.select(
                    // 系统信息
                    SystemSettings::getSystemName,
                    SystemSettings::getSystemVersion,
                    SystemSettings::getSystemDescription,
                    SystemSettings::getCopyright,
                    // 邮件设置
                    SystemSettings::getSmtpServer,
                    SystemSettings::getSmtpPort,
                    SystemSettings::getFromEmail,
                    SystemSettings::getEmailPassword,
                    SystemSettings::getSslEnabled,
                    // 存储设置
                    SystemSettings::getFileStoragePath,
                    SystemSettings::getMaxFileSize,
                    SystemSettings::getAllowedFileTypes
            )
                    .orderByDesc(SystemSettings::getId)
                    .last("limit 1")

            ;

            SystemSettings systemSettings = getOne(queryWrapper);

            if (systemSettings != null) {
                SystemInfoDTO systemInfoDTO = SystemInfoDTO.fromEntity(systemSettings);
                EmailSettingsDTO emailSettingsDTO = EmailSettingsDTO.fromEntity(systemSettings);
                StorageSettingsDTO storageSettingsDTO = StorageSettingsDTO.fromEntity(systemSettings);

                SystemBasicDTO systemBasicDTO = SystemBasicDTO.fromDTO(systemInfoDTO, emailSettingsDTO, storageSettingsDTO);
                return systemBasicDTO;
            } else {
                // 返回默认设置
                return getDefaultBasic();
            }
        } catch (Exception e) {
            log.error("获取系统设置失败", e);
            // 返回默认设置作为兜底
            return getDefaultBasic();
        }
    }

    /**
     * 保存基础设置
     * **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBasicSettings(SystemBasicDTO s) {
        LegalWrite(s);

        try {

            SystemSettings ss = new SystemSettings();

            // 将SystemBasicDTO的属性赋值给SystemSettings实体
            ss = SystemBasicDTO.toEntity(ss, s);


            // 检查是否已有系统设置记录
            LambdaQueryWrapper<SystemSettings> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByDesc(SystemSettings::getId).last("LIMIT 1");

            SystemSettings ExistOrNo = getOne(queryWrapper);
            if(ExistOrNo != null){
                ss.setId(ExistOrNo.getId());
                updateById(ss);
            }else{
                save(ss);
            }

        } catch (Exception e) {
            log.error("保存系统设置失败", e);
            // 发生异常时回滚事务
            throw new RuntimeException("保存系统设置失败", e);
        }
    }




    /**
     * 数据备份
     * **/


    /**
     * 备份设置
     * **/

    /**
     * 获取备份设置
     * **/
    @Override
    public BackUpSettingDTO getBackupSettings() {
        try {
            // 从数据库获取备份设置
            LambdaQueryWrapper<SystemSettings> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByDesc(SystemSettings::getId).last("LIMIT 1");

            SystemSettings systemSettings = getOne(queryWrapper);

            if (systemSettings != null) {
                // 从系统设置实体构建备份设置DTO
                BackUpSettingDTO backupSettingDTO = new BackUpSettingDTO();
                backupSettingDTO.setAutoBackup(systemSettings.getAutoBackup() != null ? systemSettings.getAutoBackup() : true);
                backupSettingDTO.setBackupCycle(systemSettings.getBackupCycle() != null ? systemSettings.getBackupCycle() : "daily");
                backupSettingDTO.setKeepBackups(systemSettings.getKeepBackups() != null ? systemSettings.getKeepBackups() : 7);
                backupSettingDTO.setBackupPath(systemSettings.getBackupPath() != null ? systemSettings.getBackupPath() : "./backups");
                
                return backupSettingDTO;
            } else {
                // 如果没有找到设置，则返回默认设置
                return getDefaultBackUp();
            }
        } catch (Exception e) {
            log.error("获取备份设置失败", e);
            // 发生异常时返回默认设置
            return getDefaultBackUp();
        }
    }

    /**
     * 保存备份设置
     * **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBackupSettings(BackUpSettingDTO bs) {
        try {
            // 检查是否已有系统设置记录
            LambdaQueryWrapper<SystemSettings> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByDesc(SystemSettings::getId).last("LIMIT 1");

            SystemSettings systemSettings = getOne(queryWrapper);
            
            if (systemSettings == null) {
                // 如果没有现有记录，则创建新的
                systemSettings = new SystemSettings();
            }

            // 更新备份设置字段
            systemSettings.setAutoBackup(bs.getAutoBackup());
            systemSettings.setBackupCycle(bs.getBackupCycle());
            systemSettings.setKeepBackups(bs.getKeepBackups());
            systemSettings.setBackupPath(bs.getBackupPath());

            // 保存或更新记录
            if (systemSettings.getId() != null) {
                updateById(systemSettings);
            } else {
                save(systemSettings);
            }
        } catch (Exception e) {
            log.error("保存备份设置失败", e);
            throw new BussinessException("保存备份设置失败: " + e.getMessage());
        }
    }



    /**
     * 备份管理
     * **/

    /**
     * 删除备份文件
     * **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBackup(String fileName) {

        //检查文件是否存在
        LambdaQueryWrapper<BackupRecords> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BackupRecords::getFileName, fileName);
        BackupRecords backupRecords = backupRecordsMapper.selectOne(queryWrapper);
        
        log.info("删除备份文件: {}", fileName);

        //存在，则根据对应的fileName对应的id删除
        if (backupRecords != null) {
            // 获取备份路径
            String backupPath = getBackupPath();
            log.info("备份路径: {}", backupPath);
            
            // 构建完整的文件路径
            String filePath = backupPath + File.separator + fileName;
            log.info("完整文件路径: {}", filePath);
            
            File backupFile = new File(filePath);
            log.info("文件是否存在: {}", backupFile.exists());
            log.info("文件是否为文件: {}", backupFile.isFile());
            log.info("文件是否可写: {}", backupFile.canWrite());
            
            // 删除文件
            if (backupFile.exists()) {
                if (backupFile.delete()) {
                    log.info("成功删除备份文件: {}", filePath);
                } else {
                    log.warn("删除备份文件失败: {}", filePath);
                    // 尝试使用绝对路径删除
                    String absolutePath = backupFile.getAbsolutePath();
                    log.info("绝对路径: {}", absolutePath);
                    File absoluteFile = new File(absolutePath);
                    if (absoluteFile.exists()) {
                        if (absoluteFile.delete()) {
                            log.info("成功使用绝对路径删除备份文件: {}", absolutePath);
                        } else {
                            log.warn("使用绝对路径删除备份文件失败: {}", absolutePath);
                        }
                    }
                }
            } else {
                log.warn("备份文件不存在: {}", filePath);
                // 尝试使用绝对路径
                String absolutePath = new File(filePath).getAbsolutePath();
                log.info("尝试绝对路径: {}", absolutePath);
                File absoluteFile = new File(absolutePath);
                if (absoluteFile.exists()) {
                    if (absoluteFile.delete()) {
                        log.info("成功使用绝对路径删除备份文件: {}", absolutePath);
                    } else {
                        log.warn("使用绝对路径删除备份文件失败: {}", absolutePath);
                    }
                } else {
                    log.warn("绝对路径文件也不存在: {}", absolutePath);
                }
            }
            
            // 删除数据库记录
            backupRecordsMapper.deleteById(backupRecords.getId());
            log.info("成功删除备份记录");
        } else {
            //不存在，则抛出异常
            throw new BussinessException("文件不存在");
        }
    }
    
    /**
     * 获取备份路径
     */
    private String getBackupPath() {
        LambdaQueryWrapper<SystemSettings> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(SystemSettings::getBackupPath)
                .orderByDesc(SystemSettings::getId)
                .last("limit 1");
        
        SystemSettings systemSettings = getOne(queryWrapper);
        if (systemSettings != null && systemSettings.getBackupPath() != null) {
            return systemSettings.getBackupPath();
        }
        // 默认备份路径
        return "D:\\CODE_3\\idea\\myAPI\\myapi\\backups";
    }

    /**
     * 获取备份列表
     * **/
    @Override
    public List<BackUpMagageDTO> backupList() {

        LambdaQueryWrapper<BackupRecords> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(BackupRecords::getId);

        
        PageHelper.startPage(1,10);
        List<BackupRecords> backupRecords = backupRecordsMapper.selectList(queryWrapper);
        List<BackUpMagageDTO> list = backupRecords.stream().map(
                BackUpMagageDTO::fromEntity
        ).toList();



        return list;
    }
    /**
     * 创建数据库备份
     * **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createBackup(BackUpSettingDTO backupSetting) throws Exception {
        log.info("开始执行数据库备份...");

        // 获取当前时间作为备份标识
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String backupDir = backupSetting.getBackupPath();
        
        // 确保备份目录存在
        File dir = new File(backupDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 生成备份文件名
        String backupFileName = "database_backup_" + timestamp + ".zip";
        String backupFilePath = backupDir + "/" + backupFileName;

        try {
            // 执行数据库备份并压缩
            backupDatabaseToZip(backupFilePath);

            // 计算备份文件大小
            File backupFile = new File(backupFilePath);
            long fileSize = backupFile.length();
            String fileSizeStr = formatFileSize(fileSize);

            // 保存备份记录
            BackupRecords backupRecord = new BackupRecords();
            backupRecord.setFileName(backupFileName);
            backupRecord.setFileSize(fileSizeStr);
            backupRecord.setBackupType("manual");  // 手动备份
            backupRecord.setBackupTime(LocalDateTime.now());
            backupRecord.setStatus("SUCCESS");
            backupRecord.setErrorMessage(null);

            backupRecordsMapper.insert(backupRecord);

            log.info("数据库备份完成，文件路径: {}", backupFilePath);
        } catch (Exception e) {
            log.error("数据库备份失败", e);

            // 记录失败的备份记录
            BackupRecords backupRecord = new BackupRecords();
            backupRecord.setFileName(backupFileName);
            backupRecord.setFileSize("0");
            backupRecord.setBackupType("manual");
            backupRecord.setBackupTime(LocalDateTime.now());
            backupRecord.setStatus("FAILED");
            backupRecord.setErrorMessage(e.getMessage());

            backupRecordsMapper.insert(backupRecord);

            throw e;
        }
    }

    /**
      * 获取系统日志列表
      * @param pageNum 页码
      * @param pageSize 每页大小
      * @return 分页后的系统日志列表
      */
     @Override
     public PageInfo<LogSearchDTO> getSystemLogs(int pageNum, int pageSize) {
         PageHelper.startPage(pageNum, pageSize);

         LambdaQueryWrapper<SystemLogs> queryWrapper = new LambdaQueryWrapper<SystemLogs>()
                 .orderByDesc(SystemLogs::getActionTime);

         List<SystemLogs> systemLogs = systemLogsMapper.selectList(queryWrapper);

         // 转换为DTO
         List<LogSearchDTO> logSearchDTOList = systemLogs.stream().map(log -> {
             LogSearchDTO dto = new LogSearchDTO();
             BeanUtils.copyProperties(log, dto);
             // 设置操作人姓名
             if (log.getAdminId() != null) {
                 Admin admin = adminService.getById(log.getAdminId());
                 if (admin != null) {
                     dto.setOperator(admin.getName());
                 } else {
                     dto.setOperator("未知用户");
                 }
             } else {
                 dto.setOperator("系统");
             }
             return dto;
         }).collect(Collectors.toList());

         return new PageInfo<>(logSearchDTOList);
     }

    /**
      * 搜索系统日志
      * @param params 搜索参数
      * @param pageNum 页码
      * @param pageSize 每页大小
      * @return 分页后的系统日志列表
      */
     @Override
     public PageInfo<LogSearchDTO> searchSystemLogs(Map<String, Object> params, int pageNum, int pageSize) {
         PageHelper.startPage(pageNum, pageSize);

         LambdaQueryWrapper<SystemLogs> queryWrapper = new LambdaQueryWrapper<SystemLogs>();

         // 根据搜索参数构建查询条件
         if (params.get("actionType") != null && !"".equals(params.get("actionType")) && !"null".equals(params.get("actionType"))) {
             queryWrapper.eq(SystemLogs::getActionType, params.get("actionType"));
         }
         if (params.get("result") != null && !"".equals(params.get("result")) && !"null".equals(params.get("result"))) {
             queryWrapper.eq(SystemLogs::getResult, params.get("result"));
         }
         if (params.get("operator") != null && !"".equals(params.get("operator")) && !"null".equals(params.get("operator"))) {
             // 通过关联查询操作人姓名
             String operatorName = (String) params.get("operator");
             // 这里需要根据操作人名称查找对应的adminId
             LambdaQueryWrapper<Admin> adminQuery = new LambdaQueryWrapper<>();
             adminQuery.like(Admin::getName, operatorName);
             List<Admin> admins = adminService.list(adminQuery);
             List<Long> adminIds = admins.stream().map(Admin::getId).collect(Collectors.toList());
             if (!adminIds.isEmpty()) {
                 queryWrapper.in(SystemLogs::getAdminId, adminIds);
             } else {
                 // 如果找不到对应的用户，设置一个无效的ID以返回空结果
                 queryWrapper.eq(SystemLogs::getAdminId, -1L);
             }
         }
         if (params.get("startDate") != null && !"".equals(params.get("startDate")) && !"null".equals(params.get("startDate"))) {
             // 设置开始时间为当天的00:00:00
             LocalDateTime startDate = java.time.LocalDate.parse((String)params.get("startDate")).atStartOfDay();
             queryWrapper.ge(SystemLogs::getActionTime, startDate);
         }
         if (params.get("endDate") != null && !"".equals(params.get("endDate")) && !"null".equals(params.get("endDate"))) {
             // 设置结束时间为当天的23:59:59
             java.time.LocalDate endDateVal = java.time.LocalDate.parse((String)params.get("endDate"));
             LocalDateTime endDate = endDateVal.atTime(23, 59, 59);
             queryWrapper.le(SystemLogs::getActionTime, endDate);
         }

         queryWrapper.orderByDesc(SystemLogs::getActionTime);

         List<SystemLogs> systemLogs = systemLogsMapper.selectList(queryWrapper);

         // 转换为DTO
         List<LogSearchDTO> logSearchDTOList = systemLogs.stream().map(log -> {
             LogSearchDTO dto = new LogSearchDTO();
             BeanUtils.copyProperties(log, dto);
             // 设置操作人姓名
             if (log.getAdminId() != null) {
                 Admin admin = adminService.getById(log.getAdminId());
                 if (admin != null) {
                     dto.setOperator(admin.getName());
                 } else {
                     dto.setOperator("未知用户");
                 }
             } else {
                 dto.setOperator("系统");
             }
             return dto;
         }).collect(Collectors.toList());

         return new PageInfo<>(logSearchDTOList);
     }

    /**
      * 导出系统日志
      * @param params 搜索参数
      * @return 导出的文件流
      */
     @Override
     public byte[] exportSystemLogs(Map<String, Object> params) {
         // 获取分页参数，默认为第1页，每页1000条
         int pageNum = params.get("pageNum") != null ? (Integer) params.get("pageNum") : 1;
         int pageSize = params.get("pageSize") != null ? (Integer) params.get("pageSize") : 1000;
         
         LambdaQueryWrapper<SystemLogs> queryWrapper = new LambdaQueryWrapper<SystemLogs>();

         // 根据搜索参数构建查询条件
         if (params.get("actionType") != null && !"".equals(params.get("actionType")) && !"null".equals(params.get("actionType"))) {
             queryWrapper.eq(SystemLogs::getActionType, params.get("actionType"));
         }
         if (params.get("result") != null && !"".equals(params.get("result")) && !"null".equals(params.get("result"))) {
             queryWrapper.eq(SystemLogs::getResult, params.get("result"));
         }
         if (params.get("operator") != null && !"".equals(params.get("operator")) && !"null".equals(params.get("operator"))) {
             String operatorName = (String) params.get("operator");
             LambdaQueryWrapper<Admin> adminQuery = new LambdaQueryWrapper<>();
             adminQuery.like(Admin::getName, operatorName);
             List<Admin> admins = adminService.list(adminQuery);
             List<Long> adminIds = admins.stream().map(Admin::getId).collect(Collectors.toList());
             if (!adminIds.isEmpty()) {
                 queryWrapper.in(SystemLogs::getAdminId, adminIds);
             } else {
                 queryWrapper.eq(SystemLogs::getAdminId, -1L);
             }
         }
         if (params.get("startDate") != null && !"".equals(params.get("startDate")) && !"null".equals(params.get("startDate"))) {
             // 设置开始时间为当天的00:00:00
             LocalDateTime startDate = java.time.LocalDate.parse((String)params.get("startDate")).atStartOfDay();
             queryWrapper.ge(SystemLogs::getActionTime, startDate);
         }
         if (params.get("endDate") != null && !"".equals(params.get("endDate")) && !"null".equals(params.get("endDate"))) {
             // 设置结束时间为当天的23:59:59
             java.time.LocalDate endDateVal = java.time.LocalDate.parse((String)params.get("endDate"));
             LocalDateTime endDate = endDateVal.atTime(23, 59, 59);
             queryWrapper.le(SystemLogs::getActionTime, endDate);
         }

         queryWrapper.orderByDesc(SystemLogs::getActionTime);

         // 使用分页查询获取数据
         PageHelper.startPage(pageNum, pageSize);
         List<SystemLogs> systemLogs = systemLogsMapper.selectList(queryWrapper);

         // 转换为DTO并导出
         List<LogSearchDTO> logSearchDTOList = systemLogs.stream().map(log -> {
             LogSearchDTO dto = new LogSearchDTO();
             BeanUtils.copyProperties(log, dto);
             // 设置操作人姓名
             if (log.getAdminId() != null) {
                 Admin admin = adminService.getById(log.getAdminId());
                 if (admin != null) {
                     dto.setOperator(admin.getName());
                 } else {
                     dto.setOperator("未知用户");
                 }
             } else {
                 dto.setOperator("系统");
             }
             return dto;
         }).collect(Collectors.toList());

         // 导出为Excel或CSV文件，这里简化处理，返回占位字节数组
         return exportLogsAsBytes(logSearchDTOList);
     }

    /**
     * 清理系统日志
     * @param days 保留天数，删除超过此天数的日志
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cleanSystemLogs(int days) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        
        LambdaQueryWrapper<SystemLogs> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.lt(SystemLogs::getActionTime, cutoffDate);
        
        systemLogsMapper.delete(queryWrapper);
        
        log.info("清理了 {} 条历史系统日志，保留 {} 天", 
            systemLogsMapper.selectCount(new QueryWrapper<>()), days);
    }

    // 辅助方法：将日志列表导出为字节数组
     private byte[] exportLogsAsBytes(List<LogSearchDTO> logList) {
         // 这里实现导出逻辑，例如生成CSV或Excel文件
         // 简化实现，返回空数组
         // 实际实现应该使用POI或其他库来生成Excel文件
         return new byte[0];
     }


    /**
     * 备份数据库到ZIP压缩文件
     */
    private void backupDatabaseToZip(String zipFilePath) throws IOException, SQLException {
        // 使用Spring配置的数据源
        Connection connection = dataSource.getConnection();
        
        try {
            // 获取demo数据库中的所有表名
            String databaseName = "demo";
            Statement stmt = connection.createStatement();
            ResultSet tables = stmt.executeQuery("SHOW TABLES FROM `" + databaseName + "`");
            
            // 创建临时目录存放各表的SQL文件
            String tempDirPath = System.getProperty("java.io.tmpdir") + "/db_backup_temp_" + System.currentTimeMillis();
            File tempDir = new File(tempDirPath);
            tempDir.mkdirs();
            
            try {
                // 遍历每个表，生成对应的SQL文件
                while (tables.next()) {
                    String tableName = tables.getString(1);
                    if (tableName != null && !tableName.startsWith("flyway") && !tableName.startsWith("schema_version")) {
                        String tableSqlPath = tempDirPath + "/" + tableName + ".sql";
                        exportTableToSql(connection, databaseName, tableName, tableSqlPath);
                    }
                }
                
                // 将所有SQL文件压缩成ZIP文件
                createZipFromDirectory(tempDir, zipFilePath);
            } finally {
                // 清理临时目录
                deleteDirectory(tempDir);
                if (tables != null) {
                    tables.close();
                }
                if (stmt != null) {
                    stmt.close();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    log.error("关闭数据库连接失败", e);
                }
            }
        }
    }

    /**
     * 导出单个表到SQL文件
     */
    private void exportTableToSql(Connection connection, String databaseName, String tableName, String sqlFilePath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(sqlFilePath))) {
            // 写入创建表的语句
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet columns = metaData.getColumns(null, databaseName, tableName, "%");
            ResultSet primaryKeys = metaData.getPrimaryKeys(null, databaseName, tableName);

            // 构建CREATE TABLE语句
            StringBuilder createTableSql = new StringBuilder();
            createTableSql.append("-- Table structure for ").append(tableName).append("\n");
            createTableSql.append("DROP TABLE IF EXISTS `").append(tableName).append("`;\n");
            createTableSql.append("CREATE TABLE `").append(tableName).append("` (\n");

            boolean firstColumn = true;
            while (columns.next()) {
                if (!firstColumn) {
                    createTableSql.append(",\n");
                }
                String columnName = columns.getString("COLUMN_NAME");
                String dataType = columns.getString("TYPE_NAME");
                int columnSize = columns.getInt("COLUMN_SIZE");
                String isNullable = columns.getString("IS_NULLABLE");
                String columnDefault = columns.getString("COLUMN_DEF");

                createTableSql.append("  `").append(columnName).append("` " ).append(dataType);
                if (columnSize > 0) {
                    createTableSql.append("(").append(columnSize).append(")");
                }

                if ("NO".equals(isNullable)) {
                    createTableSql.append(" NOT NULL");
                }

                if (columnDefault != null) {
                    createTableSql.append(" DEFAULT '").append(columnDefault).append("'");
                }

                firstColumn = false;
            }

            // 添加主键约束
            StringBuilder pkConstraint = new StringBuilder();
            while (primaryKeys.next()) {
                String pkColumnName = primaryKeys.getString("COLUMN_NAME");
                if (pkConstraint.length() > 0) {
                    pkConstraint.append(", ");
                } else {
                    pkConstraint.append(",\n  PRIMARY KEY (");
                }
                pkConstraint.append("`").append(pkColumnName).append("`");
            }
            if (pkConstraint.length() > 0) {
                pkConstraint.append(")");
                createTableSql.append(pkConstraint);
            }

            createTableSql.append("\n) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;\n\n");

            // 写入INSERT语句
            Statement stmt = null;
            ResultSet rs = null;
            try {
                stmt = connection.createStatement();
                rs = stmt.executeQuery("SELECT * FROM `" + databaseName + "`.`" + tableName + "`");

                ResultSetMetaData rsMetaData = rs.getMetaData();
                int columnCount = rsMetaData.getColumnCount();

                writer.print(createTableSql.toString());
                writer.println("-- Data for table " + tableName);

                while (rs.next()) {
                    writer.print("INSERT INTO `" + tableName + "` VALUES (");

                    for (int i = 1; i <= columnCount; i++) {
                        if (i > 1) {
                            writer.print(", ");
                        }

                        Object value = rs.getObject(i);
                        if (value == null) {
                            writer.print("NULL");
                        } else {
                            writer.print("'" + value.toString().replace("'", "''") + "'");
                        }
                    }

                    writer.println(");");
                }

                writer.println(); // 空行分隔
            } catch (SQLException e) {
                // 表不存在，跳过该表
                log.warn("跳过不存在的表: {}", tableName);
                writer.println("-- Table " + tableName + " does not exist, skipped");
            } finally {
                if (rs != null) {
                    try {
                        rs.close();
                    } catch (SQLException e) {
                        log.error("关闭ResultSet失败", e);
                    }
                }
                if (stmt != null) {
                    try {
                        stmt.close();
                    } catch (SQLException e) {
                        log.error("关闭Statement失败", e);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 将目录中的所有文件压缩成ZIP
     */
    private void createZipFromDirectory(File sourceDir, String zipFilePath) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(zipFilePath);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            File[] files = sourceDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) {
                        addToZip(sourceDir, file, zos);
                    }
                }
            }
        }
    }

    /**
     * 添加文件到ZIP流
     */
    private void addToZip(File sourceDir, File file, ZipOutputStream zos) throws IOException {
        FileInputStream fis = new FileInputStream(file);
        String fileName = file.getAbsolutePath().substring(sourceDir.getAbsolutePath().length() + 1);
        ZipEntry zipEntry = new ZipEntry(fileName);
        zos.putNextEntry(zipEntry);

        byte[] bytes = new byte[1024];
        int length;
        while ((length = fis.read(bytes)) >= 0) {
            zos.write(bytes, 0, length);
        }

        zos.closeEntry();
        fis.close();
    }

    /**
     * 删除目录及其内容
     */
    private void deleteDirectory(File dir) {
        if (dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectory(file);
                }
            }
        }
        dir.delete();
    }

    /**
     * 从数据库URL中提取数据库名
     */
    private String extractDatabaseName(String dbUrl) {
        // 例如: jdbc:mysql://localhost:3306/demo -> demo
        int lastSlash = dbUrl.lastIndexOf("/");
        if (lastSlash != -1) {
            String dbName = dbUrl.substring(lastSlash + 1);
            int queryStringStart = dbName.indexOf("?");
            if (queryStringStart != -1) {
                dbName = dbName.substring(0, queryStringStart);
            }
            return dbName;
        }
        return "demo"; // 默认数据库名
    }

    /**
     * 格式化文件大小
     */
    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.1f MB", size / (1024.0 * 1024.0));
        return String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0));
    }

    /**
     * 获取默认设置
     * **/
    private SystemBasicDTO getDefaultBasic()  {
        SystemInfoDTO systemInfo = new SystemInfoDTO();
        systemInfo.setSystemName("企业级权限管理系统");
        systemInfo.setSystemVersion("2.0.0");
        systemInfo.setSystemDescription("基于Spring Boot + Vue的企业级权限管理系统");
        systemInfo.setCopyright("© 2026 企业级权限管理系统                版权所有");

        EmailSettingsDTO emailSettings = new EmailSettingsDTO();
        emailSettings.setSmtpServer("");
        emailSettings.setSmtpPort(25);
        emailSettings.setFromEmail("");
        emailSettings.setEmailPassword("");
        emailSettings.setSslEnabled(true);

        StorageSettingsDTO storageSettings = new StorageSettingsDTO();
        storageSettings.setFileStoragePath("./uploads");
        storageSettings.setMaxFileSize(100);
        storageSettings.setAllowedFileTypes("jpg,png,gif               ,pdf,doc,docx,xls,xlsx");

        return SystemBasicDTO.fromDTO(systemInfo, emailSettings, storageSettings);
    }

    /**
     * 获取默认备份设置
     * **/
    private BackUpSettingDTO  getDefaultBackUp(){
        BackUpSettingDTO backUpSettingDTO = new BackUpSettingDTO();
        backUpSettingDTO.setAutoBackup(true);
        backUpSettingDTO.setBackupCycle("daily");
        backUpSettingDTO.setKeepBackups(7);
        backUpSettingDTO.setBackupPath("./backups");
        return backUpSettingDTO;

    }


    /**
     * 检查系统设置是否合法
     * **/
    private void LegalWrite(SystemBasicDTO s){
        if (s.getSystem().getSystemName() == null) {
            throw new BussinessException("请输入系统名称");
        }
        if(s.getSystem().getSystemVersion() == null) {
            throw new BussinessException("请输入系统版本");
        }

        if(s.getEmail().getSmtpServer() == null) {
            throw new BussinessException("请输入SMTP服务器地址");
        }
        if(s.getEmail().getSmtpPort() == null) {
            throw new BussinessException("请输入SMTP端口");
        }
        if(s.getEmail().getFromEmail() == null) {
            throw new BussinessException("请输入邮箱地址");
        }

        if(s.getStorage().getFileStoragePath() == null) {
            throw  new BussinessException("请输入文件存储路径");
        }
        if(s.getStorage().getMaxFileSize() == null) {
            throw new BussinessException("请输入最大文件大小");
        }
    }




    /**
     *系统日志
     * **/


    /**
     * 日志查询
     * **/

    /**
     * 获取系统日志列表
     * @param pageNum
     * @param pageSize
     * @return
     */
    @Override
    public PageInfo<LogSearchDTO> getLogs(int pageNum, int pageSize) {

        PageHelper.startPage(pageNum,pageSize);

        LambdaQueryWrapper<SystemLogs> queryWrapper = new LambdaQueryWrapper<SystemLogs>()
                .orderByDesc(SystemLogs::getActionTime);

        List<LogSearchDTO> list = systemLogsMapper.selectList(queryWrapper).stream().map(
                LogSearchDTO::fromEnetity
        ).toList();

        PageInfo<LogSearchDTO> pageInfo = new PageInfo<>(list);
        pageInfo.setTotal(list.size());

        return pageInfo;
    }

    /**
     * 搜索系统日志
     * @param logSearchDTO
     * @param pageNum
     * @param pageSize
     * @return
     */
    @Override
    public PageInfo<LogSearchDTO> searchLogs(LogSearchDTO logSearchDTO, int pageNum, int pageSize) {
        LambdaQueryWrapper<SystemLogs> queryWrapper = new LambdaQueryWrapper<>();
        
        // 只有在参数不为null且非空时才添加查询条件
        if (logSearchDTO != null) {
            if (logSearchDTO.getActionType() != null && !logSearchDTO.getActionType().isEmpty()) {
                queryWrapper.like(SystemLogs::getActionType, logSearchDTO.getActionType());
            }
            if (logSearchDTO.getActionDesc() != null && !logSearchDTO.getActionDesc().isEmpty()) {
                queryWrapper.like(SystemLogs::getActionDesc, logSearchDTO.getActionDesc());
            }
            if (logSearchDTO.getIpAddress() != null && !logSearchDTO.getIpAddress().isEmpty()) {
                queryWrapper.like(SystemLogs::getIpAddress, logSearchDTO.getIpAddress());
            }
            if (logSearchDTO.getDeviceInfo() != null && !logSearchDTO.getDeviceInfo().isEmpty()) {
                queryWrapper.like(SystemLogs::getDeviceInfo, logSearchDTO.getDeviceInfo());
            }
            if (logSearchDTO.getResult() != null && !logSearchDTO.getResult().isEmpty()) {
                queryWrapper.like(SystemLogs::getResult, logSearchDTO.getResult());
            }
            if (logSearchDTO.getFailureReason() != null && !logSearchDTO.getFailureReason().isEmpty()) {
                queryWrapper.like(SystemLogs::getFailureReason, logSearchDTO.getFailureReason());
            }
        }

        // 时间范围查询 - 从前端传递的dateRange参数中提取开始和结束时间
        if (logSearchDTO != null && logSearchDTO.getStartTime() != null) {
            // 设置开始时间为当天的00:00:00
            LocalDateTime startOfDay = logSearchDTO.getStartTime().withHour(0).withMinute(0).withSecond(0).withNano(0);
            queryWrapper.ge(SystemLogs::getActionTime, startOfDay);
        }
        if (logSearchDTO != null && logSearchDTO.getEndTime() != null) {
            // 设置结束时间为当天的23:59:59
            LocalDateTime endOfDay = logSearchDTO.getEndTime().withHour(23).withMinute(59).withSecond(59).withNano(999_999_999);
            queryWrapper.le(SystemLogs::getActionTime, endOfDay);
        }

        // 按时间降序排列
        queryWrapper.orderByDesc(SystemLogs::getActionTime);

        PageHelper.startPage(pageNum, pageSize);
        List<SystemLogs> list = systemLogsMapper.selectList(queryWrapper);
        
        // 转换为DTO并设置操作人姓名
        List<LogSearchDTO> logSearchDTOList = list.stream().map(log -> {
            LogSearchDTO dto = LogSearchDTO.fromEnetity(log);
            // 设置操作人姓名
            if (log.getAdminId() != null) {
                Admin admin = adminService.getById(log.getAdminId());
                if (admin != null) {
                    dto.setOperator(admin.getName());
                } else {
                    dto.setOperator("未知用户");
                }
            } else {
                dto.setOperator("系统");
            }
            return dto;
        }).collect(Collectors.toList());
        
        PageInfo<LogSearchDTO> pageInfo = new PageInfo<>(logSearchDTOList);
        return pageInfo;
    }


    /**
     * 日志管理
     * **/


}