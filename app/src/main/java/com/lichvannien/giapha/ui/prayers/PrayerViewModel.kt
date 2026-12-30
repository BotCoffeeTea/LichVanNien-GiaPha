package com.lichvannien.giapha.ui.prayers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichvannien.giapha.data.PrayerRepository
import com.lichvannien.giapha.data.PrayerState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PrayerViewModel(
    private val repository: PrayerRepository,
) : ViewModel() {
    val state: StateFlow<PrayerState> = repository.state

    fun reload() {
        viewModelScope.launch { repository.reload() }
    }
}
