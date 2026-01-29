package realty.recommend.domain.database

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDateTime

@Entity
@Table(name = "avm_trace_log")
class AvmTraceLog(
    clientIp: String,
    url: String,
    success: String,
    endDt: LocalDateTime?
    ) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JdbcTypeCode(SqlTypes.INTEGER)
    @Column(name = "idx", nullable = false)
    var idx: Long = 0L

    @Column(name = "client_ip")
    var clientIp: String =  clientIp

    var url: String = url

    var success: String = success

    @Column(name ="connection_dt")
    var connectionDt: LocalDateTime = LocalDateTime.now()

    @Column(name = "end_dt")
    var endDt: LocalDateTime? = endDt
}