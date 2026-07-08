package com.example.bootiful.framework;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.AliasFor;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.lang.annotation.*;
import java.util.Collection;

@ComponentScan
@EnableTransactionManagement
@PropertySource("classpath:/application.properties")
@Configuration
class MyConfiguration {

    @Bean
    TransactionTemplate transactionTemplate(PlatformTransactionManager txManager) {
        return new TransactionTemplate(txManager);
    }

    @Bean
    DriverManagerDataSource dataSource(
            @Value("${spring.datasource.username}") String username,
            Environment environment) {
//        var username = environment.getProperty("spring.datasource.username");
        var password = environment.getProperty("spring.datasource.password");
        var url = environment.getProperty("spring.datasource.url");
        return new DriverManagerDataSource(url, username, password);
    }

    @Bean
    JdbcClient jdbcClient(DataSource dataSource) {
        return JdbcClient.create(dataSource);
    }

    @Bean
    DataSourceTransactionManager dataSourceTransactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    static MyBeanFactoryPostProcessor myBeanFactoryPostProcessor() {
        return new MyBeanFactoryPostProcessor();
    }

    static class MyBeanFactoryPostProcessor implements BeanFactoryPostProcessor {

        @Override
        public void postProcessBeanFactory(
                ConfigurableListableBeanFactory beanFactory) throws BeansException {

            for (var beanName : beanFactory.getBeanDefinitionNames()) {
                var beanDefinition = beanFactory.getBeanDefinition(beanName);
                var type = beanFactory.getType(beanName);
                IO.println("beanName: " + beanName + ", type: " + type + ", beanDefinition: " + beanDefinition);
            }
        }
    }


}

public class BootifulApplication {

    public static void main(String[] args) {
        var applicationContext = new AnnotationConfigApplicationContext(MyConfiguration.class);
        var txDogRepository1 = applicationContext.getBean(DogRepository.class);
        test(txDogRepository1);
        applicationContext.close();
    }

    static void test(DogRepository dogRepository) {
        dogRepository.findAll().forEach(IO::println);
    }
}


@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Repository
@interface BootifulRepository {

    @AliasFor(annotation = Component.class)
    String value() default "";
}


// @Service
// @Controller
// @Repository
@BootifulRepository
@Transactional
class DogRepository {

    private final JdbcClient db;

    DogRepository(JdbcClient db) {
        this.db = db;
    }

    public Collection<Dog> findAll() {
        return this.db
                .sql("select * from dog")
                .query((rs, _) -> new Dog(rs.getInt("id"), rs.getString("name")))
                .list();
    }
}

record Dog(int id, String name) {
}


//interface Tx {
//}
/// @PostConstruct void init() {
///         IO.println("@PostConstruct");
///     }
/// @Override public void afterPropertiesSet() throws Exception {
///         IO.println("afterPropertiesSet");
///         Assert.notNull(this.db, "db must not be null");
///     }
/// @PreDestroy void preDestroy() {
///         IO.println("@PreDestroy");
///     }
/// @Override public void destroy() throws Exception {
///         IO.println("destroy");
///     }
//
//    @Bean
//    DogRepository dogRepository(JdbcClient jdbcClient) {
//        return new DogRepository(jdbcClient);
//    }
//

// PropertySource
// - jndi
// - environment variables
// - system properties
// - command line arguments
// - hashicorp vault
// - spring cloud config server
//
//
//interface DogRepository {
//    Collection<Dog> findAll();
//}

/*class Transactions {

    static Object transactional(TransactionTemplate transactionTemplate,
                                Object target) {
        var pfb = new ProxyFactoryBean();
        pfb.addAdvice((MethodInterceptor) invocation ->
                doInTransaction(transactionTemplate,
                        target, invocation.getMethod(), invocation.getArguments()));
        pfb.setTarget(target);
        pfb.setProxyTargetClass(true);
        for (var i : target.getClass().getInterfaces()) {
            pfb.addInterface(i);
        }
        return pfb.getObject();

    }

    private static Object doInTransaction(TransactionTemplate template,
                                          Object target,
                                          Method method, Object... args) {
        IO.println("inside " + method.getName() + " with args " + Arrays.toString(args));

        return template.execute(_ -> {
            try {
                return method.invoke(target, args);
            }//
            catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }
}*/

// composition
// specialization
/*
class TransactionalDogRepository implements DogRepository {

    private final DogRepository target;

    private final TransactionTemplate transactionTemplate;

    TransactionalDogRepository(TransactionTemplate transactionTemplate, DogRepository target) {
        this.target = target;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public Collection<Dog> findAll() {
        return this.transactionTemplate.execute(_ -> target.findAll());
    }
}
*/

// .jars
// .class
// classes added to a ClassLoader
// Class<?> clzz = Class.forName("com.example.bootiful.DogRepository");
// Object object = clzz.newInstance(...);
 /*static Object transactional(TransactionTemplate transactionTemplate,
                                Object target) {
        for (var i : target.getClass().getInterfaces())
            IO.println("adding " + i.getName());
        return Proxy.newProxyInstance(
                target.getClass().getClassLoader(),
                target.getClass().getInterfaces(),
                (proxy1, method, args) -> doInTransaction(transactionTemplate,
                        target, method, args));
    }*/


// spring framework
// - dependency injection
// - portable service abstractions
// - aspect-oriented programming
//
// spring boot
// - autoconfiguration


// start tx
// - work 1
// - work 2
// - work 3
// commit tx || rollback tx


// SQL (JDBC, Exposed, Hibernate, JPA, JDO, JOOQ, MyBatis, JDBI, ...)
// Neo4j
// MongoDB
// Redis
// JMS
// Kafka
// RabbitMQ + AMQP
// JTA (JDBC, JPA, JMS, CCA)
// ...


// ingest: .xml, java configuration, component scanning, ...
// BeanDefinition
// - BeanFactoryPostProcessor
// beans
// - Object is constructed
// - BeanPostProcessors
//  -- beforeInitialization
// - afterPropertiesSet
// -- afterInitialization

//
//static class TransactionalBeanPostProcessor implements BeanPostProcessor {
//
//    private final BeanFactory factory;
//
//    TransactionalBeanPostProcessor(BeanFactory factory) {
//        this.factory = factory;
//    }
//
//    @Override
//    public @Nullable Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
//        return bean;
//    }
//
//    @Override
//    public @Nullable Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
//        if (bean instanceof Tx) {
//            IO.println("creating Tx for " + beanName);
//            var tt = factory.getBean(TransactionTemplate.class);
//            return Transactions.transactional(tt, bean);
//        }
//        return bean;
//    }
//}

/// @Bean static TransactionalBeanPostProcessor transactionalBeanPostProcessor(BeanFactory beanFactory) {
///         return new TransactionalBeanPostProcessor(beanFactory);
///     }