package com.enterprise.batch.model;

import jakarta.persistence.*;
import org.springframework.web.multipart.MultipartFile;

@Entity
@Table(name = "BATCH_FILE")
public class BatchFile
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @Column(name = "FILENAME")
    private String fileName;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "S3FILEKEY")
    private String s3FileKey;

    @Column(name = "FILETYPE")
    private String fileType;

    @Transient
    private MultipartFile binaryFile;

    public long getId()
    {
        return id;
    }

    public void setId(long id)
    {
        this.id = id;
    }

    public String getFileName()
    {
        return fileName;
    }

    public void setFileName(String fileName)
    {
        this.fileName = fileName;
    }

    public String getUserId()
    {
        return userId;
    }

    public void setUserId(String userId)
    {
        this.userId = userId;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getS3FileKey()
    {
        return s3FileKey;
    }

    public void setS3FileKey(String s3FileKey)
    {
        this.s3FileKey = s3FileKey;
    }

    public String getFileType()
    {
        return fileType;
    }

    public void setFileType(String fileType)
    {
        this.fileType = fileType;
    }

    public MultipartFile getBinaryFile()
    {
        return binaryFile;
    }

    public void setBinaryFile(MultipartFile binaryFile)
    {
        this.binaryFile = binaryFile;
    }
}
