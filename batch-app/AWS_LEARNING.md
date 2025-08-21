# AWS LEARNINGS


* ### S3 Storage
  * Quite simple to create S3 storage bucket
  * But to be able to use it from code you have to create a user
    using IAM service and we have to provide the S3fullaccess policy or
    depending on the use use to that user and after creating the use 
    we have to generate Access key which will create a access key and 
    secret access key which is what we'll be using in our application 
    properties so that it application and access the S3 buckets


* ### Retaion Database Service(RDS)
  * It was quite hard to setup this because of the CloudGuru restrictions
    but is simple.
  * Before creating an RDS instance we first have to create a Security Group
    . That is we have to whitelist out IP or where our application is hosted
    so that it can connect to that RDS instance.
  * To create a Security Group go to EC2 instance dashboard and you'll
    find security groups option. Create a SG and the main thing is in
    **Inbound Rules** you have to whitelist the IP for DB/TCP protocol
    for the port of the database.
  * Once SG is cerated go to RDS create an instance and add the new
    SG created as the Security Group for that Database.


* ### ElasticBeanStalk
  * It is to deploy your application and provides a quick setup in an EC2 only.
    You can also do that yourself by creating an EC2 instance. but it provides
    quick setup and takes care of domain related things.
  * To deploy and application create an Environment by selecting the application
    pre-requisites like java version and adding the artifact. You may want a
    web-server to be able to handle requests.
  * You'll have to create service role and profile which aws provides an option
    there itself to create this and you can any time update the ec2 keys to
    access the EC2 where your application will be deployed.
  * In this case as I had already setup the database so I didn't choose option
    to create a DB instance again instead I'll use the I created.
  * Imp to select the VPC and all.
  * Rest things are optional to be set.
  * Main thing is in application property file we are using some variables. We
    have to some how pass those variables to the application. So there is an 
    Environment Properties section so we have to define all the properties and 
    there values there. 
  * And Most Importantly SpringBoot generally runs on 8080 port so we have to
    till Beanstalk to run it on 8080 using `PORT` property. Otherwise it don't run.
  * Example
    ![img.png](img.png)
