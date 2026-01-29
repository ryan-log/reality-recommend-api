package realty.recommend.domain.database

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDateTime

@Entity
@Table(name = "avm_api_callback_time_log")
class AvmApiCallbackTimeLog(
    host: String,
    startDt: LocalDateTime,
    traceIdx: Long
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JdbcTypeCode(SqlTypes.INTEGER)
    @Column(name = "idx", nullable = false)
    var idx: Long = 0L

    @Column(name = "host")
    var host: String = host

    @Column(name = "start_dt")
    var startDt: LocalDateTime = startDt

    @Column(name = "end_dt")
    var endDt: LocalDateTime? = null

    @Column(name = "response")
    var response: String? = null

    @Column(name = "status_code")
    var statusCode: Int? = null

    @Column(name = "trace_idx")
    var traceIdx: Long = traceIdx

}