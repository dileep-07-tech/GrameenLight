package com.grameenlight.viewmodel

import androidx.lifecycle.ViewModel
import com.grameenlight.data.repository.ComplaintRepository
import com.grameenlight.data.repository.PoleRepository
import com.grameenlight.util.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val poleRepository: PoleRepository,
    private val complaintRepository: ComplaintRepository,
    val prefs: PreferenceManager
) : ViewModel() {

    val username: Flow<String> = prefs.username
    val workingCount: Flow<Int> = poleRepository.getWorkingCount()
    val fusedCount: Flow<Int> = poleRepository.getFusedCount()
    val daytimeOnCount: Flow<Int> = poleRepository.getDaytimeOnCount()
    val fixedComplaintsCount: Flow<Int> = complaintRepository.getFixedCount()
    val totalComplaintsCount: Flow<Int> = complaintRepository.getTotalCount()
}
