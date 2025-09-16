package com.example.reportsearch.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.common.NetResult
import com.example.data.repository.ReportRepositoryImpl
import com.example.domain.model.Report
import com.example.domain.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportSearchViewModel @Inject constructor(private val reportRepository: ReportRepository) : ViewModel()
{

    var query by mutableStateOf("")
        private set

    private val _reportSearchState = MutableStateFlow<ReportSearchState>(ReportSearchState.Idle)
    val reportSearchState: StateFlow<ReportSearchState> = _reportSearchState.asStateFlow()

    fun onQueryChange(newQuery: String) {
        query = newQuery
    }

    fun searchReport() {
        // TODO: Implement search functionality
        viewModelScope.launch {
            reportRepository.fetchReportBy(query).collect {result ->
                when (result)
                {
                    is NetResult.StartLoading -> {
                        _reportSearchState.value = ReportSearchState.Loading
                    }
                    is NetResult.StopLoading -> {
                        // Handle stop loading state if needed
                    }
                    is NetResult.Success -> {
                        _reportSearchState.value = ReportSearchState.Success(result.data)
                    }
                    is NetResult.Error -> {
                        _reportSearchState.value = ReportSearchState.Error("Failed to find")
                    }
                }


                }


        }

    }
}

sealed class ReportSearchState {
    object Idle : ReportSearchState()
    object Loading : ReportSearchState()
    data class Success(val report: Report) : ReportSearchState()
    data class Error(val message: String) : ReportSearchState()
}