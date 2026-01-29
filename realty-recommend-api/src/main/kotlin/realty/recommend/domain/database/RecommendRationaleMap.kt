package realty.recommend.domain.database

import jakarta.persistence.*
import org.hibernate.Hibernate

@Entity
@Table(name = "KMS_recommend_rationale_map_")
data class RecommendRationaleMap(
    @Id
    @Column(name = "seq")
    val seq: Long,
    @Column(name = "hashtag_name")
    val hashtagName: String,
    @Column(name = "display_type")
    val displayType: String,
    @Column(name = "ref_column_1")
    val refColumn1: String?,
    @Column(name = "ref_column_2")
    val refColumn2: String?,
    @Column(name = "ref_column_3")
    val refColumn3: String?,
    @Column(name = "ref_column_4")
    val refColumn4: String?,
    @Column(name = "display_message")
    val displayMessage: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) return false
        other as RecommendRationaleMap

        return seq == other.seq
    }

    override fun hashCode(): Int = javaClass.hashCode()

    @Override
    override fun toString(): String {
        return this::class.simpleName + "(seq = $seq )"
    }
}