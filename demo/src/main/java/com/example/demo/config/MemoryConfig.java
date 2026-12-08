package com.example.demo.config;
import org.springframework.context.annotation.*;
import org.springframework.transaction.*;
import org.springframework.transaction.support.*;
@Configuration @Profile("memory")
public class MemoryConfig {
 @Bean PlatformTransactionManager transactionManager() {
  return new AbstractPlatformTransactionManager() {
   protected Object doGetTransaction() { return new Object(); }
   protected void doBegin(Object transaction, TransactionDefinition definition) {}
   protected void doCommit(DefaultTransactionStatus status) {}
   protected void doRollback(DefaultTransactionStatus status) {}
  };
 }
}
