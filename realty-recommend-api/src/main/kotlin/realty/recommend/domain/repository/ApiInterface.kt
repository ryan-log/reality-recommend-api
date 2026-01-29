package realty.recommend.domain.repository

import realty.recommend.domain.dto.PostGetHouseRecDTO
import realty.recommend.domain.dto.RequestCalHashTagDTO
import realty.recommend.domain.dto.ResponseCalHashTagDTO
import realty.recommend.domain.dto.ResponseGetHouseRecDTO
import retrofit2.http.POST
import retrofit2.Call
import retrofit2.http.Body

interface ApiInterface {
    @POST("public/api/v1/get_house_rec/get_house_rec/run")
    fun postGetHouseRec(@Body postDTO: PostGetHouseRecDTO): Call<ResponseGetHouseRecDTO>

    @POST("public/api/v1/get_house_rec/cal_hashtag/run")
    fun postCalHashTag(@Body postDTO: RequestCalHashTagDTO): Call<ResponseCalHashTagDTO>
}