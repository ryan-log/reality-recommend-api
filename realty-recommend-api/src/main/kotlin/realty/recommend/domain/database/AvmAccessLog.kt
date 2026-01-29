package realty.recommend.domain.database

import jakarta.persistence.*
import jakarta.validation.Payload
import org.hibernate.Hibernate
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDateTime

@Entity
@Table(name = "avm_access_log")
class AvmAccessLog(
    clientIp: String,
    url: String,
    statusCode: Int,
    payload: String,
    message: String,
    traceIdx: Long
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JdbcTypeCode(SqlTypes.INTEGER)
    @Column(name = "idx", nullable = false)
    var idx: Long = 0L

    @Column(name = "client_ip")
    var clientIp: String =  clientIp

    var url: String = url

    @Column(name = "status_code")
    var statusCode: Int = statusCode

    @Column(name ="created_dt")
    var createdDt: LocalDateTime = LocalDateTime.now()

    var payload: String = payload

    var message: String = message

    @Column(name = "trace_idx")
    var traceIdx: Long = traceIdx
}