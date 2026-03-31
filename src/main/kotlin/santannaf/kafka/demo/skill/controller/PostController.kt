package santannaf.kafka.demo.skill.controller

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import santannaf.kafka.demo.skill.model.Post
import santannaf.kafka.demo.skill.producer.PostsKafkaProducer

@RestController
@RequestMapping("/posts")
class PostController(
    private val producer: PostsKafkaProducer
) {

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun publish(@RequestBody post: Post) {
        producer.sendEvent(post)
    }
}
