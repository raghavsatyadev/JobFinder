package io.github.raghavsatyadev.jobfinder.shared.remote

import io.github.raghavsatyadev.jobfinder.shared.model.InterviewPrepStatus
import io.github.raghavsatyadev.jobfinder.shared.repository.InterviewPrepRepository

/** Interview prep over `/v1/jobs/{id}/interview-prep`. */
class RemoteInterviewPrepRepository(private val api: RemoteApi) : InterviewPrepRepository {
  override suspend fun requestPrep(jobId: Long, write: Boolean): InterviewPrepStatus =
    api.post(
      "/jobs/$jobId/interview-prep" + if (write) "?write=true" else "",
      InterviewPrepStatus.serializer(),
    )
}
