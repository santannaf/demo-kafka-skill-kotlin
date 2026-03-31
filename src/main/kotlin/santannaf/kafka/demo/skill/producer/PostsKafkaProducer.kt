package santannaf.kafka.demo.skill.producer

import org.apache.avro.SchemaBuilder
import org.apache.avro.generic.GenericData
import org.apache.avro.generic.GenericRecord
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component
import santannaf.kafka.demo.skill.model.Post

@Component
class PostsKafkaProducer(
    private val kafkaTemplate: KafkaTemplate<String, Any>,
    @Value($$"${kafka.topic.posts}") private val topic: String
) {

    private val log = LoggerFactory.getLogger(javaClass)

    companion object {
        private val POST_SCHEMA = SchemaBuilder.record("Post")
            .namespace("santannaf.kafka.demo.skill.model")
            .fields()
            .requiredLong("id")
            .requiredString("title")
            .requiredString("userId")
            .requiredString("body")
            .endRecord()
    }

    fun sendEvent(post: Post) {
        val event = toRecord(post)

        kafkaTemplate.send(topic, event).handle { _, error ->
            if (error != null) {
                log.error("Error publishing event: {}", error.message)
            } else {
                log.info("Event sent successfully to topic [{}]", topic)
            }
            null
        }
    }

    private fun toRecord(post: Post): GenericRecord {
        return GenericData.Record(POST_SCHEMA).apply {
            put("id", post.id)
            put("title", post.title)
            put("userId", post.userId)
            put("body", post.body)
        }
    }
}
