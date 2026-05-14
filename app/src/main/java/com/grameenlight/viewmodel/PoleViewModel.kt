package com.grameenlight.viewmodel

import androidx.lifecycle.ViewModel
import com.grameenlight.data.repository.ComplaintRepository
import com.grameenlight.data.repository.PoleRepository
import com.grameenlight.domain.model.Complaint
import com.grameenlight.domain.model.Pole
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class PoleViewModel @Inject constructor(
    private val poleRepository: PoleRepository,
    private val complaintRepository: ComplaintRepository
) : ViewModel() {

    val poles: Flow<List<Pole>> = poleRepository.getAllPoles()

    suspend fun getPole(id: Int): Pole? = poleRepository.getPoleById(id)

    fun getComplaintsForPole(poleId: Int): Flow<List<Complaint>> =
        complaintRepository.getComplaintsForPole(poleId)
}
