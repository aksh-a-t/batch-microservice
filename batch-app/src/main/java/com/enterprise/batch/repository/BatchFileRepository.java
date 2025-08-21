package com.enterprise.batch.repository;

import com.enterprise.batch.model.BatchFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BatchFileRepository extends JpaRepository<BatchFile, Long>
{

    @Query("SELECT DISTINCT u.userId FROM BatchFile u WHERE u.status = 'Pending' AND u.fileType=?1"
            + " AND NOT EXISTS (SELECT 1 FROM BatchFile u2 WHERE u2.userId = u.userId "
            + " AND u2.status = 'Processing' AND u2.fileType=?1) GROUP BY u.userId"
            + " ORDER BY MIN(u.id) LIMIT ?2")
    List<String> findUserIdForPendingFiles(String fileType, int limit);

    @Query(value = "SELECT * FROM (SELECT ID ,FILENAME ,FILETYPE ,S3FILEKEY ,STATUS ,USER_ID ,"
            + " row_number() over(PARTITION BY USER_ID ORDER BY ID ) AS idx FROM batch_file"
            + " WHERE STATUS = 'Pending' AND FILETYPE = :fileType AND  user_id IN (:userList))"
            + " tbl WHERE idx <=2", nativeQuery = true)
    List<BatchFile> findFirst2BatchFilesPerUser(@Param("userList") List<String> userIds,
            @Param("fileType") String type);

    @Modifying
    @Query("UPDATE BatchFile bf set bf.status = :status WHERE bf.id IN (:idList)")
    int updateBatchFileStatus(@Param("status") String status, @Param("idList") List<Long> idList);

}

