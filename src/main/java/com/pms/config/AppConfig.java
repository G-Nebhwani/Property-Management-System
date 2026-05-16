package com.pms.config;

import java.util.concurrent.Executor;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableJpaAuditing
@EnableAsync // ✅ IMPORTANT FIX (missing in your code)
public class AppConfig {

	@Bean
	public ModelMapper modelMapper() {
		ModelMapper mapper = new ModelMapper();
		mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT).setFieldMatchingEnabled(true) // ✅
																												// safer
																												// mapping
				.setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE);
		return mapper;
	}

	@Bean(name = "asyncExecutor")
	public Executor asyncExecutor() {

		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

		executor.setCorePoolSize(10); // 🔥 improved
		executor.setMaxPoolSize(50); // 🔥 better for notifications/emails
		executor.setQueueCapacity(200);
		executor.setThreadNamePrefix("PMS-ASYNC-");

		executor.setWaitForTasksToCompleteOnShutdown(true); // ✅ safe shutdown
		executor.setAwaitTerminationSeconds(30);

		executor.initialize();
		return executor;
	}
}