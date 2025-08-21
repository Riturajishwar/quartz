package quartz.quartz.config;

import org.quartz.spi.TriggerFiredBundle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
public class QuartzConfig {

    private final ApplicationContext applicationContext;

    @Value("${quartz.scheduler.instanceName}")
    private String instanceName;

    @Value("${quartz.scheduler.instanceId}")
    private String instanceId;

    @Value("${quartz.jobStore.class}")
    private String jobStoreClass;

    @Value("${quartz.jobStore.driverDelegateClass}")
    private String driverDelegateClass;

    @Value("${quartz.jobStore.tablePrefix}")
    private String tablePrefix;

    @Value("${quartz.jobStore.isClustered}")
    private String isClustered;

    @Value("${quartz.jobStore.dataSource}")
    private String dataSource;

    @Value("${quartz.dataSource.myDS.driver}")
    private String dataSourceDriver;

    @Value("${quartz.dataSource.myDS.url}")
    private String dataSourceUrl;

    @Value("${quartz.dataSource.myDS.user}")
    private String dataSourceUser;

    @Value("${quartz.dataSource.myDS.password}")
    private String dataSourcePassword;

    @Value("${quartz.dataSource.myDS.maxConnections}")
    private String maxConnections;

    @Value("${quartz.threadPool.class}")
    private String threadPoolClass;

    @Value("${quartz.threadPool.threadCount}")
    private String threadCount;

    @Autowired
    public QuartzConfig(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Bean
    public SpringBeanJobFactory springBeanJobFactory() {
        return new AutowiringSpringBeanJobFactory(applicationContext.getAutowireCapableBeanFactory());
    }

    @Bean
    public SchedulerFactoryBean schedulerFactoryBean(DataSource dataSource) {
        SchedulerFactoryBean schedulerFactory = new SchedulerFactoryBean();
        schedulerFactory.setJobFactory(springBeanJobFactory());
        schedulerFactory.setDataSource(dataSource);
        schedulerFactory.setQuartzProperties(quartzProperties());
        schedulerFactory.setWaitForJobsToCompleteOnShutdown(true);
        schedulerFactory.setStartupDelay(5);
        return schedulerFactory;
    }

    @Bean
    public Properties quartzProperties() {
        Properties properties = new Properties();
        properties.setProperty("org.quartz.scheduler.instanceName", instanceName);
        properties.setProperty("org.quartz.scheduler.instanceId", instanceId);
        properties.setProperty("org.quartz.jobStore.class", jobStoreClass);
        properties.setProperty("org.quartz.jobStore.driverDelegateClass", driverDelegateClass);
        properties.setProperty("org.quartz.jobStore.tablePrefix", tablePrefix);
        properties.setProperty("org.quartz.jobStore.isClustered", isClustered);
        properties.setProperty("org.quartz.jobStore.dataSource", dataSource);
        properties.setProperty("org.quartz.jobStore.clusterCheckinInterval", "10000");
        properties.setProperty("org.quartz.dataSource.myDS.driver", dataSourceDriver);
        properties.setProperty("org.quartz.dataSource.myDS.URL", dataSourceUrl);
        properties.setProperty("org.quartz.dataSource.myDS.user", dataSourceUser);
        properties.setProperty("org.quartz.dataSource.myDS.password", dataSourcePassword);
        properties.setProperty("org.quartz.dataSource.myDS.maxConnections", maxConnections);

        properties.setProperty("org.quartz.threadPool.class", threadPoolClass);
        properties.setProperty("org.quartz.threadPool.threadCount", threadCount);

        return properties;
    }

    private static class AutowiringSpringBeanJobFactory extends SpringBeanJobFactory {
        private final AutowireCapableBeanFactory beanFactory;

        public AutowiringSpringBeanJobFactory(AutowireCapableBeanFactory beanFactory) {
            this.beanFactory = beanFactory;
        }

        @Override
        protected Object createJobInstance(TriggerFiredBundle bundle) throws Exception {
            Object job = super.createJobInstance(bundle);
            beanFactory.autowireBean(job);
            return job;
        }
    }
}