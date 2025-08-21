## Learnings

* #### How to create @Beans in @Confguration and use of @Qualifier
    * You can create beans of any class whether its your custom class or any library e.g. Aws S3Client and if you want
      multiple objects/beans of smae class just provide a name to bean and use @Qualifier with bean name to use that
      bean instance.

* #### Implementing Producer Consumer Problem using BlockingQueue in a Spring managed Application
    * Refer [CompanyBatchFileProcessor.java PostConstruct](src/main/java/com/enterprise/batch/processor/CompanyBatchFileProcessor.java)
    * Here we are create a Thread Pool using @PostConstruct with the consumer method in it already which keeps on
      checking the queue for any elements in it, if queue is empty then the Thread in the pool will wait utill someone
      adds something in queue. Thereby solving Producer Consumer Problem managed using ThreadPool

* #### Interrupted Concept in Multi-Threading
    * Refer you NOTES
    * InterruptedException
    * Thread.currentThread().isInterrupted()
    * Thread.interrupt() [Current or Some other Thread]

* #### Database Lockings
    * Optimistic and Pessimistic Locking
    * LockModeType.PESSIMISTIC_WRITE will lock the rows even for reading, so in our case it will lock other servers
      to read same record thereby ensuring locking.
    * Good Hack or Concept in Pessimistic DB Locking
        * You don't have to Lock the actual rows instead you can acquire lock on some dummy table/row and perform you
          logic after that locking on actual row, this way you can perform multiple/complex queries in a single
          transaction. Refer [BatchFileService.java]

* #### Design Patterns
    * Strategy Design Pattern
    * Chain of Responsibility Design Pattern
    * Builder Design Pattern
    * Factory Design Pattern
    * Single Responsibility Principle
    * Open/Closed Principle

* #### SQL Tricks
    * Try to use **Exists** and **Not Exists** instead of IN Clause which has a limit of 1000 elements whereas Exists
      and Not Exists does not have such limit and is faster in execution.

* #### CompletableFuture allOf behaviour
  * allOf() waits for ALL futures to complete 
  * If ANY future completes exceptionally, allOf() also completes exceptionally 
  * When .join() is called on an exceptionally completed future, it throws CompletionException
  * Based on requirement we have to handle this. In our Batch
    Application case we don't want whole file records to fail
    any record failed. so we have to handle the exception and let it be.

* #### Handling Thread Death issue
  * Thread death happens when a exception is thrown which is not handled in this case the thread will die which can
    halt the entire process. In [CompanyBatchFileProcessor.java](com.enterprise.batch.processor.CompanyBatchFileProcessor.java)
    in process method which is called by the Post construct consumer, **its very important** that no exception reaches startConsumer
    or PostConstruct otherwise the thread will die and since its fixed thread pool the process might halt if all threads die.

* #### Virtual Threads
  * Virtual Threads are light weight threads handled by JVM which are like use and throw threads. In log files in case of thread name
    virtual-<ID> is printed and since these are use and throw these ID no will become large as long as the application is up.
    We are using Virtual Threads in batches first to ensure XMS is not bombarded with alot of requests though they'll have rate limiting
    and secondly we can create n no of threads which can cause issues.

### Imp things I wanted to achieve
* Wanted a generic file type(txt,csv,excel) reader class independent of 
the file type so that it could be used for any file type thats why it returns a list of String 
having each row content.

* Reading the file content and creating the proper obje based on the column position
goes in the Model itself separate and confined. Model
is created so that reading the col position logic is not 
scattered everywhere. wherever needed mostly in clients object can be used
