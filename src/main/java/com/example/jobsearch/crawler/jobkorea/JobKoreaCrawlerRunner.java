package com.example.jobsearch.crawler.jobkorea;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "crawler.jobkorea.enabled", havingValue = "true")
public class JobKoreaCrawlerRunner implements ApplicationRunner {

    private final JobKoreaCrawler crawler;

    public JobKoreaCrawlerRunner(JobKoreaCrawler crawler) {
        this.crawler = crawler;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        JobKoreaSearchCondition condition = JobKoreaSearchCondition.defaultCondition();
        for (String optionName : args.getOptionNames()) {
            if (optionName.startsWith("jk.")) {
                String jobKoreaParamName = optionName.substring("jk.".length());
                condition = condition.withParams(jobKoreaParamName, args.getOptionValues(optionName));
            }
        }


        List<JobKoreaJobPosting> postings = crawler.crawlJobList(condition);

        System.out.println("==== JobKorea postings: " + postings.size() + " ====");
        for (JobKoreaJobPosting posting : postings) {
            System.out.printf(
                    "[%s] %s | %s | %s | %s | %s%n",
                    posting.recruitId(),
                    posting.companyName(),
                    posting.title(),
                    String.join(", ", posting.conditions()),
                    posting.deadline(),
                    posting.detailUrl()
            );
        }
    }
}
