package cr.ac.utn.avistacr

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cr.ac.utn.avistacr.adapter.SightingAdapter
import cr.ac.utn.avistacr.data.repository.RepositoryProvider
import cr.ac.utn.avistacr.domain.model.AnimalType
import cr.ac.utn.avistacr.domain.model.Province
import cr.ac.utn.avistacr.domain.model.SortOrder
import cr.ac.utn.avistacr.util.DateUtils
import cr.ac.utn.avistacr.util.NavigationUtils
import cr.ac.utn.avistacr.util.labelRes
import cr.ac.utn.avistacr.viewmodel.SightingListViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: SightingListViewModel
    private lateinit var adapter: SightingAdapter
    private lateinit var txtSearch: EditText
    private lateinit var spnType: Spinner
    private lateinit var spnProvince: Spinner
    private lateinit var spnSort: Spinner
    private lateinit var btnFromDate: Button
    private lateinit var btnToDate: Button
    private lateinit var btnClearFilters: Button
    private lateinit var tvCount: TextView
    private lateinit var tvEmpty: TextView

    private val animalTypes = AnimalType.entries
    private val provinces = Province.entries
    private val sortOrders = SortOrder.entries

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = SightingListViewModel(RepositoryProvider.getSightingRepository(this))

        txtSearch = findViewById(R.id.txtSearch_Main)
        spnType = findViewById(R.id.spnType_Main)
        spnProvince = findViewById(R.id.spnProvince_Main)
        spnSort = findViewById(R.id.spnSort_Main)
        btnFromDate = findViewById(R.id.btnFromDate_Main)
        btnToDate = findViewById(R.id.btnToDate_Main)
        btnClearFilters = findViewById(R.id.btnClearFilters_Main)
        tvCount = findViewById(R.id.tvCount_Main)
        tvEmpty = findViewById(R.id.tvEmpty_Main)
        val rvSightings = findViewById<RecyclerView>(R.id.rvSightings_Main)

        adapter = SightingAdapter { sighting ->
            NavigationUtils.openActivity(this, SightingDetailActivity::class.java, sighting.id)
        }
        rvSightings.layoutManager = LinearLayoutManager(this)
        rvSightings.adapter = adapter

        setupSpinners()

        txtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setQuery(s.toString())
                refreshList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnFromDate.setOnClickListener {
            showDatePicker(viewModel.filter.fromDateMillis) { millis ->
                viewModel.setDateRange(millis, viewModel.filter.toDateMillis)
                refreshList()
            }
        }

        btnToDate.setOnClickListener {
            showDatePicker(viewModel.filter.toDateMillis) { millis ->
                viewModel.setDateRange(viewModel.filter.fromDateMillis, millis)
                refreshList()
            }
        }

        btnClearFilters.setOnClickListener {
            txtSearch.setText("")
            spnType.setSelection(0)
            spnProvince.setSelection(0)
            viewModel.clearFilters()
            refreshList()
        }

        findViewById<Button>(R.id.btnAddNew_Main).setOnClickListener {
            NavigationUtils.openActivity(this, SightingFormActivity::class.java)
        }

        findViewById<Button>(R.id.btnMap_Main).setOnClickListener {
            NavigationUtils.openActivity(this, MapActivity::class.java)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun setupSpinners() {
        val typeOptions = mutableListOf(getString(R.string.filter_type_all))
        for (type in animalTypes) {
            typeOptions.add(getString(type.labelRes()))
        }
        spnType.adapter = createAdapter(typeOptions)

        val provinceOptions = mutableListOf(getString(R.string.filter_province_all))
        for (province in provinces) {
            provinceOptions.add(getString(province.labelRes()))
        }
        spnProvince.adapter = createAdapter(provinceOptions)

        val sortOptions = mutableListOf<String>()
        for (sortOrder in sortOrders) {
            sortOptions.add(getString(sortOrder.labelRes()))
        }
        spnSort.adapter = createAdapter(sortOptions)

        spnType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.setType(if (position == 0) null else animalTypes[position - 1])
                refreshList()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spnProvince.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.setProvince(if (position == 0) null else provinces[position - 1])
                refreshList()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spnSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.setSortOrder(sortOrders[position])
                refreshList()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun createAdapter(items: List<String>): ArrayAdapter<String> {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        return adapter
    }

    private fun refreshList() {
        lifecycleScope.launch {
            try {
                val sightings = viewModel.getSightings()
                val filter = viewModel.filter

                adapter.submitList(sightings)
                tvCount.text = getString(R.string.sighting_count, sightings.size)

                tvEmpty.isVisible = sightings.isEmpty()
                tvEmpty.setText(
                    if (filter.isActive) R.string.empty_filter_message
                    else R.string.empty_list_message
                )
                btnClearFilters.isVisible = filter.isActive

                val from = filter.fromDateMillis
                btnFromDate.text = if (from != null) DateUtils.formatDate(from)
                else getString(R.string.filter_from_date)

                val to = filter.toDateMillis
                btnToDate.text = if (to != null) DateUtils.formatDate(to)
                else getString(R.string.filter_to_date)
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, e.message.toString(), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showDatePicker(currentMillis: Long?, onDateSelected: (Long) -> Unit) {
        val calendar = Calendar.getInstance()
        if (currentMillis != null) {
            calendar.timeInMillis = currentMillis
        }

        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                onDateSelected(DateUtils.toMillis(year, month + 1, dayOfMonth))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }
}
