package com.batchuninstaller

import android.app.Activity
import android.content.Intent
import android.net.Uri
import java.util.Queue
import java.util.LinkedList

/**
 * Helper class to manage batch uninstallation of apps
 */
class UninstallHelper {
    companion object {
        const val REQUEST_UNINSTALL = 1001
    }
    
    private val uninstallQueue: Queue<AppInfo> = LinkedList()
    
    /**
     * Start batch uninstallation process for selected apps
     *
     * @param activity The activity context
     * @param apps List of apps to uninstall
     */
    fun startBatchUninstall(activity: Activity, apps: List<AppInfo>) {
        uninstallQueue.clear()
        uninstallQueue.addAll(apps)
        
        if (uninstallQueue.isNotEmpty()) {
            uninstallNextApp(activity)
        }
    }
    
    /**
     * Continue uninstallation process with next app in queue
     *
     * @param activity The activity context
     */
    fun continueUninstall(activity: Activity) {
        if (uninstallQueue.isNotEmpty()) {
            uninstallNextApp(activity)
        }
    }
    
    /**
     * Check if there are more apps waiting to be uninstalled
     *
     * @return true if there are apps in queue, false otherwise
     */
    fun hasMoreAppsToUninstall(): Boolean {
        return uninstallQueue.isNotEmpty()
    }
    
    /**
     * Uninstall the next app in the queue
     *
     * @param activity The activity context
     */
    private fun uninstallNextApp(activity: Activity) {
        val app = uninstallQueue.poll() ?: return
        
        val packageUri = Uri.parse("package:${app.packageName}")
        val uninstallIntent = Intent(Intent.ACTION_UNINSTALL_PACKAGE, packageUri)
        uninstallIntent.putExtra(Intent.EXTRA_RETURN_RESULT, true)
        activity.startActivityForResult(uninstallIntent, REQUEST_UNINSTALL)
    }
}
