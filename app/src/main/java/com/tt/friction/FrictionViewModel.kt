package com.tt.friction

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tt.friction.data.FrictionDbHelper
import com.tt.friction.data.FrictionItem
import com.tt.friction.data.FrictionLog
import com.tt.friction.data.FrictionRepository
import com.tt.friction.data.ItemDraft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class UiState(
    val items: List<FrictionItem> = emptyList(),
    val logs: List<FrictionLog> = emptyList(),
)

class FrictionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FrictionRepository(FrictionDbHelper(application))
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) { refresh() }
    }

    suspend fun saveItem(item: FrictionItem?, draft: ItemDraft) = mutate {
        if (item == null) {
            repository.addItem(draft)
        } else {
            repository.updateItem(
                item.copy(
                    title = draft.title,
                    category = draft.category,
                    defaultMinutes = draft.defaultMinutes,
                    automatable = draft.automatable,
                )
            )
        }
    }

    suspend fun setAutomatable(item: FrictionItem, automatable: Boolean) = mutate {
        repository.updateItem(item.copy(automatable = automatable))
    }

    suspend fun deleteItem(id: Long) = mutate { repository.deleteItem(id) }

    /** 记录一次发生，返回这条记录的 id，供“撤销”使用。 */
    suspend fun log(itemId: Long, minutes: Int): Long = withContext(Dispatchers.IO) {
        val id = repository.addLog(itemId, minutes, System.currentTimeMillis())
        refresh()
        id
    }

    suspend fun deleteLog(id: Long) = mutate { repository.deleteLog(id) }

    /** 修改某一次发生的实际耗时。 */
    suspend fun updateLogMinutes(id: Long, minutes: Int) = mutate { repository.updateLogMinutes(id, minutes) }

    private suspend fun mutate(block: FrictionRepository.() -> Unit) = withContext(Dispatchers.IO) {
        repository.block()
        refresh()
    }

    private fun refresh() {
        _state.value = UiState(repository.items(), repository.logs())
    }
}
