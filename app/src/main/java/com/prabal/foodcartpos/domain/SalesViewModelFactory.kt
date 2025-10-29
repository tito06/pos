import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.prabal.foodcartpos.data.repository.SalesRepository
import com.prabal.foodcartpos.ui.viewmodel.SalesViewModel

@Suppress("UNCHECKED_CAST")
class SalesViewModelFactory(private val repository: SalesRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SalesViewModel::class.java)) {
            return SalesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
