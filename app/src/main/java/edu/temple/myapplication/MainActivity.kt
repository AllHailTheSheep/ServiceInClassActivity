package edu.temple.myapplication

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.widget.AdapterView
import android.widget.Button
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    private var mBound: Boolean = false
    private var serviceBinder: TimerService.TimerBinder? = null
    private var optionsMenu: Menu? = null

    /** Defines callbacks for service binding, passed to bindService().  */
    private val connection = object : ServiceConnection {

        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            // We've bound to LocalService, cast the IBinder and get LocalService instance.
            val binder = service as TimerService.TimerBinder
            serviceBinder = binder
            mBound = true
            // now set up handler
            var handler = object : Handler(Looper.getMainLooper()) {
                override fun handleMessage(msg: Message) {
                    super.handleMessage(msg)
                    findViewById<TextView>(R.id.textView).text = msg.what.toString()
                }
            }
            binder.setHandler(handler)
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            mBound = false
            serviceBinder = null
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.menu, menu)
        optionsMenu = menu
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.start -> {
                val binder = serviceBinder
                binder?.isRunning?.let { it ->
                    if (!it) {
                        binder.start(10)
                        item.setIcon(android.R.drawable.ic_media_pause)
                    } else if (binder.isRunning && !binder.paused) {
                        binder.pause()
                        item.setIcon(android.R.drawable.ic_media_play)
                    } else if (binder.isRunning && binder.paused) {
                        binder.pause()
                        item.setIcon(android.R.drawable.ic_media_pause)
                    }
                }
                true
            }
            R.id.stop -> {
                serviceBinder?.stop()
                findViewById<TextView>(R.id.textView).text = 0.toString()
                optionsMenu?.findItem(R.id.start)?.setIcon(android.R.drawable.ic_media_play)
                true
            }
            else -> return true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Intent(this, TimerService::class.java).also { intent ->
            bindService(intent, connection, Context.BIND_AUTO_CREATE)
        }
    }

    override fun onDestroy() {
        if (mBound) {
            unbindService(connection)
            mBound = false
        }
        super.onDestroy()
    }
}