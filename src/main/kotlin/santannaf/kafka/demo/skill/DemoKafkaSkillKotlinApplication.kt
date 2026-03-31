package santannaf.kafka.demo.skill

import com.tanna.annotation.EnabledArchKafka
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
@EnabledArchKafka(appName = "demo-kafka-skill-kotlin")
class DemoKafkaSkillKotlinApplication

fun main(args: Array<String>) {
    runApplication<DemoKafkaSkillKotlinApplication>(*args)
}
