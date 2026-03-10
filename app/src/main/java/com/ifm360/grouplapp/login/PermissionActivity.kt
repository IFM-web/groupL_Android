package com.ifm360.grouplapp.login

import android.Manifest
import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.ifm360.grouplapp.databinding.ActivityPermissionBinding
import com.ifm360.grouplapp.shared_preference.SaveUsersInSharedPreference

class PermissionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPermissionBinding
    var ctx: Context? = null
    var askPermission = false
    private var navigatedToSettings = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_permission)
        binding = ActivityPermissionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ctx = this@PermissionActivity
        binding.continueTv.setOnClickListener {
            askPermission = true
            checkPermission()
            //requestPermissions()



        }


        binding.cancelTv.setOnClickListener {
            finish()
        }


    }

    /*private fun checkPermission() {
        if (ContextCompat.checkSelfPermission(
                this@PermissionActivity,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            // Fine Location permission is granted
            // Check if current android version >= 11, if >= 11 check for Background Location permission
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (ContextCompat.checkSelfPermission(
                        this@PermissionActivity,
                        Manifest.permission.ACCESS_BACKGROUND_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    askPermissionForBackgroundUsage()
                    // Background Location Permission is granted so do your work here

                } else {
                    // Ask for Background Location Permission
                    askPermissionForBackgroundUsage()
                }
            }
        } else {
            // Fine Location Permission is not granted so ask for permission
            askForLocationPermission()
        }
    }*/

    private fun checkPermission() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            askForLocationPermission()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_BACKGROUND_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                askPermissionForBackgroundUsage()
                return
            }
        }

        proceedToLogin()
    }


    private fun askForLocationPermission() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(
                this@PermissionActivity,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        ) {
            AlertDialog.Builder(this)
                .setTitle("Permission Needed!")
                .setMessage("Location Permission Needed!")
                .setPositiveButton("OK",
                    DialogInterface.OnClickListener { dialog, which ->
                        ActivityCompat.requestPermissions(
                            this@PermissionActivity, arrayOf<String>(
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ), LOCATION_PERMISSION_CODE
                        )
                    })
                .setNegativeButton("CANCEL", DialogInterface.OnClickListener { dialog, which ->
                    // Permission is denied by the user
                })
                .create().show()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf<String>(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_CODE
            )
        }
    }

    /*@RequiresApi(Build.VERSION_CODES.Q)
    private fun askPermissionForBackgroundUsage() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(
                this@PermissionActivity,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION
            )
        ) {
            AlertDialog.Builder(this)
                .setTitle("Permission Needed!")
                .setMessage("Background Location Permission Needed!, tap \"Allow all time in the next screen\"")
                .setPositiveButton("OK",
                    DialogInterface.OnClickListener { dialog, which ->
                        ActivityCompat.requestPermissions(
                            this@PermissionActivity, arrayOf<String>(
                                Manifest.permission.ACCESS_BACKGROUND_LOCATION
                            ), BACKGROUND_LOCATION_PERMISSION_CODE
                        )
                    })
                .setNegativeButton("CANCEL", DialogInterface.OnClickListener { dialog, which ->
                    // User declined for Background Location Permission.
                })
                .create().show()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf<String>(Manifest.permission.ACCESS_BACKGROUND_LOCATION),
                BACKGROUND_LOCATION_PERMISSION_CODE
            )
        }
    }*/

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun askPermissionForBackgroundUsage() {

        AlertDialog.Builder(this)
            .setTitle("Allow Background Location")
            .setMessage(
                "To enable background location, go to Settings → Permissions → Location → Allow all the time"
            )
            .setPositiveButton("Open Settings") { _, _ ->
                navigatedToSettings = true
                openAppSettings()
            }
            .setNegativeButton("Not now") { _, _ ->
                showLimitedAccessScreen()
            }
            .setCancelable(false)
            .show()
    }
    private fun openAppSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
        )
        startActivity(intent)
    }
    private fun showLimitedAccessScreen() {
        AlertDialog.Builder(this)
            .setTitle("Permission Not Granted")
            .setMessage(
                "Background location is required for full functionality. You can continue with limited access or enable it later from settings."
            )
            .setPositiveButton("Continue") { _, _ ->
                proceedToLogin()
            }
            .setNegativeButton("Exit") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }




    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // User granted location permission
                // Now check if android version >= 11, if >= 11 check for Background Location Permission
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    if (ContextCompat.checkSelfPermission(
                            this@PermissionActivity,
                            Manifest.permission.ACCESS_BACKGROUND_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        proceedToLogin()
                        // Background Location Permission is granted so do your work here
                    } else {
                        // Ask for Background Location Permission
                        askPermissionForBackgroundUsage()
                    }
                }else {
                    // For versions below Android 11, proceed directly to login
                    proceedToLogin()
                }
            } else {
                // User denied location permission
            }
        } else if (requestCode == BACKGROUND_LOCATION_PERMISSION_CODE && grantResults.isNotEmpty()) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                SaveUsersInSharedPreference.savePermissionId(ctx!!,"1")
                // User granted for Background Location Permission.
                val intent = Intent(this@PermissionActivity, RegistrationScreen::class.java)
                startActivity(intent)
                finish()

            } else {
                // User declined for Background Location Permission.
            }
        }
    }

    private fun proceedToLogin() {
        SaveUsersInSharedPreference.savePermissionId(ctx!!,"1")
        // Start LoginActivity
        val intent = Intent(this@PermissionActivity, RegistrationScreen::class.java)
        startActivity(intent)
        finish()
    }

    companion object {
        private const val PERMISSION_REQUEST_CODE = 123
        private const val BACKGROUND_LOCATION_PERMISSION_CODE = 121
        private const val LOCATION_PERMISSION_CODE = 120
    }

    override fun onResume() {
        super.onResume()
        if (navigatedToSettings) {
            navigatedToSettings = false

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_BACKGROUND_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                proceedToLogin()
            } else {
                showLimitedAccessScreen()
            }
        }
    }
}