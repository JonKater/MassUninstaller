package com.batchuninstaller

import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AppAdapter
    private lateinit var uninstallButton: FloatingActionButton
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private val appList = mutableListOf<AppInfo>()
    private val uninstallHelper = UninstallHelper()
    private var sortBy = SortType.NAME

    enum class SortType {
        NAME, SIZE, INSTALL_DATE
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Initialize UI components
        recyclerView = findViewById(R.id.recyclerViewApps)
        uninstallButton = findViewById(R.id.fabUninstall)
        swipeRefreshLayout = findViewById(R.id.swipeRefresh)
        
        // Set up RecyclerView
        adapter = AppAdapter(appList) { updateButtonState() }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        
        // Set up swipe refresh
        swipeRefreshLayout.setOnRefreshListener {
            loadApps()
        }
        
        // Set up uninstall button
        uninstallButton.setOnClickListener {
            uninstallSelectedApps()
        }
        uninstallButton.visibility = View.GONE
        
        // Load apps when activity starts
        loadApps()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        
        // Setup search functionality
        val searchItem = menu.findItem(R.id.action_search)
        val searchView = searchItem.actionView as SearchView
        
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                adapter.filter(newText ?: "")
                return true
            }
        })
        
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.sort_by_name -> {
                sortBy = SortType.NAME
                loadApps()
                true
            }
            R.id.sort_by_size -> {
                sortBy = SortType.SIZE
                loadApps()
                true
            }
            R.id.sort_by_date -> {
                sortBy = SortType.INSTALL_DATE
                loadApps()
                true
            }
            R.id.action_select_all -> {
                adapter.selectAll()
                updateButtonState()
                true
            }
            R.id.action_deselect_all -> {
                adapter.deselectAll()
                updateButtonState()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun loadApps() {
        CoroutineScope(Dispatchers.Main).launch {
            swipeRefreshLayout.isRefreshing = true
            
            withContext(Dispatchers.IO) {
                try {
                    val installedApps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
                    appList.clear()
                    
                    for (appInfo in installedApps) {
                        // Skip system apps
                        if (packageManager.getLaunchIntentForPackage(appInfo.packageName) == null) {
                            continue
                        }
                        
                        // Skip our own app
                        if (appInfo.packageName == packageName) {
                            continue
                        }
                        
                        val name = packageManager.getApplicationLabel(appInfo).toString()
                        val icon = packageManager.getApplicationIcon(appInfo)
                        val packageName = appInfo.packageName
                        
                        // Get app size (approximate)
                        var size = 0L
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            val stats = packageManager.getPackageSizeInfo(packageName, 0)
                            size = stats.codeSize + stats.dataSize + stats.cacheSize
                        }
                        
                        // Get install date
                        var installDate = 0L
                        try {
                            val packageInfo = packageManager.getPackageInfo(packageName, 0)
                            installDate = packageInfo.firstInstallTime
                        } catch (e: Exception) {
                            // Ignore errors
                        }
                        
                        appList.add(AppInfo(name, packageName, icon, size, installDate))
                    }
                    
                    // Sort the list
                    when (sortBy) {
                        SortType.NAME -> appList.sortBy { it.name.lowercase() }
                        SortType.SIZE -> appList.sortByDescending { it.size }
                        SortType.INSTALL_DATE -> appList.sortByDescending { it.installDate }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            
            adapter.updateOriginalList(appList)
            swipeRefreshLayout.isRefreshing = false
            updateButtonState()
        }
    }

    private fun updateButtonState() {
        if (adapter.getSelectedItems().isEmpty()) {
            uninstallButton.visibility = View.GONE
        } else {
            uninstallButton.visibility = View.VISIBLE
        }
    }

    private fun uninstallSelectedApps() {
        val selectedApps = adapter.getSelectedItems()
        
        if (selectedApps.isEmpty()) {
            Snackbar.make(recyclerView, "No apps selected", Snackbar.LENGTH_SHORT).show()
            return
        }
        
        // Show confirmation dialog
        AlertDialog.Builder(this)
            .setTitle("Uninstall Apps")
            .setMessage("Are you sure you want to uninstall ${selectedApps.size} selected apps?")
            .setPositiveButton("Uninstall") { _, _ ->
                uninstallHelper.startBatchUninstall(this, selectedApps)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == UninstallHelper.REQUEST_UNINSTALL) {
            // Reload the app list after uninstallation
            loadApps()
            
            if (uninstallHelper.hasMoreAppsToUninstall()) {
                uninstallHelper.continueUninstall(this)
            } else {
                Snackbar.make(recyclerView, "Uninstallation process completed", Snackbar.LENGTH_LONG).show()
            }
        }
    }
}
