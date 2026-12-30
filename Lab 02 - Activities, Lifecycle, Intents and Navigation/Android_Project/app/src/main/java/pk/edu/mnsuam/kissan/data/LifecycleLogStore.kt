package pk.edu.mnsuam.kissan.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LifecycleEvent(
    val sequence: Int,
    val timestamp: String,
    val callback: String,
    val detail: String
)

object LifecycleLogStore {
    private val formatter = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
    private var counter = 0
    private val _events = MutableStateFlow<List<LifecycleEvent>>(emptyList())
    val events: StateFlow<List<LifecycleEvent>> = _events.asStateFlow()

    fun record(callback: String, detail: String = "") {
        counter += 1
        val event = LifecycleEvent(
            sequence = counter,
            timestamp = formatter.format(Date()),
            callback = callback,
            detail = detail
        )
        _events.update { current -> (listOf(event) + current).take(40) }
    }

    fun clear() {
        counter = 0
        _events.value = emptyList()
    }
}
