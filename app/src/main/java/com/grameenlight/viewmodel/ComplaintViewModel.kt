package com.grameenlight.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.data.repository.ComplaintRepository
import com.grameenlight.domain.model.Complaint
import com.grameenlight.domain.model.IssueType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ComplaintViewModel @Inject constructor(
    private val complaintRepository: ComplaintRepository
) : ViewModel() {

    val allComplaints: Flow<List<Complaint>> = complaintRepository.getAllComplaints()

    private val _submittedComplaintId = MutableStateFlow<String?>(null)
    val submittedComplaintId: StateFlow<String?> = _submittedComplaintId

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting

    fun submitComplaint(poleId: Int, issueType: IssueType, description: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val id = complaintRepository.submitComplaint(poleId, issueType, description)
            _submittedComplaintId.value = id
            _isSubmitting.value = false
        }
    }

    fun clearSubmission() {
        _submittedComplaintId.value = null
    }

    suspend fun getComplaint(id: String): Complaint? =
        complaintRepository.getComplaintById(id)

    fun advanceStatus(complaintId: String) {
        viewModelScope.launch {
            complaintRepository.advanceStatus(complaintId)
        }
    }
}
