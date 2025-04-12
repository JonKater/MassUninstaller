package com.batchuninstaller

import android.text.format.Formatter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppAdapter(
    private var appList: List<AppInfo>,
    private val onSelectionChanged: () -> Unit
) : RecyclerView.Adapter<AppAdapter.AppViewHolder>() {

    private var originalList: List<AppInfo> = appList.toList()
    private val selectedApps = mutableSetOf<String>()
    
    fun updateOriginalList(newList: List<AppInfo>) {
        originalList = newList.toList()
        appList = originalList
        notifyDataSetChanged()
    }
    
    fun filter(query: String) {
        appList = if (query.isEmpty()) {
            originalList
        } else {
            originalList.filter { 
                it.name.contains(query, ignoreCase = true) || 
                it.packageName.contains(query, ignoreCase = true) 
            }
        }
        notifyDataSetChanged()
    }
    
    fun selectAll() {
        appList.forEach { selectedApps.add(it.packageName) }
        notifyDataSetChanged()
        onSelectionChanged()
    }
    
    fun deselectAll() {
        selectedApps.clear()
        notifyDataSetChanged()
        onSelectionChanged()
    }
    
    fun getSelectedItems(): List<AppInfo> {
        return appList.filter { selectedApps.contains(it.packageName) }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app, parent, false)
        return AppViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        val app = appList[position]
        holder.bind(app, selectedApps.contains(app.packageName))
    }

    override fun getItemCount(): Int = appList.size

    inner class AppViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val appIcon: ImageView = itemView.findViewById(R.id.imageViewAppIcon)
        private val appName: TextView = itemView.findViewById(R.id.textViewAppName)
        private val appPackage: TextView = itemView.findViewById(R.id.textViewPackageName)
        private val appSize: TextView = itemView.findViewById(R.id.textViewAppSize)
        private val installDate: TextView = itemView.findViewById(R.id.textViewInstallDate)
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkBoxSelect)
        
        fun bind(app: AppInfo, isSelected: Boolean) {
            appIcon.setImageDrawable(app.icon)
            appName.text = app.name
            appPackage.text = app.packageName
            
            // Format app size
            val formattedSize = if (app.size > 0) {
                Formatter.formatFileSize(itemView.context, app.size)
            } else {
                "Size unknown"
            }
            appSize.text = formattedSize
            
            // Format install date
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            installDate.text = if (app.installDate > 0) {
                "Installed: ${dateFormat.format(Date(app.installDate))}"
            } else {
                ""
            }
            
            // Handle selection
            checkBox.isChecked = isSelected
            
            // Set click listeners
            itemView.setOnClickListener {
                checkBox.toggle()
                if (checkBox.isChecked) {
                    selectedApps.add(app.packageName)
                } else {
                    selectedApps.remove(app.packageName)
                }
                onSelectionChanged()
            }
            
            checkBox.setOnClickListener {
                if (checkBox.isChecked) {
                    selectedApps.add(app.packageName)
                } else {
                    selectedApps.remove(app.packageName)
                }
                onSelectionChanged()
            }
        }
    }
}
