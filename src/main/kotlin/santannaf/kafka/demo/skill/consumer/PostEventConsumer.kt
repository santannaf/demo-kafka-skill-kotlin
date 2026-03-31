package santannaf.kafka.demo.skill.consumer

import org.apache.avro.generic.GenericRecord
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.stereotype.Component

@Component
class PostEventConsumer {

    private val log = LoggerFactory.getLogger(javaClass)

    @KafkaListener(topics = ["\${kafka.topic.posts}"], groupId = "\${kafka.arch.consumer.consumer-group-id}")
    fun onMessage(event: ConsumerRecord<String, GenericRecord>, ack: Acknowledgment) {
        try {
            val record = event.value()
            log.info(
                "[PostEventConsumer] Event received: id={}, title={}, userId={}, body={}",
                record["id"],
                record["title"],
                record["userId"],
                record["body"]
            )
            ack.acknowledge()
        } catch (e: Exception) {
            log.error("[PostEventConsumer] Error processing event: {}", e.message)
        }
    }
}
