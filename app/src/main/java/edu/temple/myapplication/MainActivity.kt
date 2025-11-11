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
import android.widget.Button
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    private var mBound: Boolean = false
    private var serviceBinder: TimerService.TimerBinder? = null
    lateinit var handler: Handler

    /** Defines callbacks for service binding, passed to bindService().  */
    private val connection = object : ServiceConnection {

        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            // We've bound to LocalService, cast the IBinder and get LocalService instance.
            val binder = service as TimerService.TimerBinder
            serviceBinder = binder
            mBound = true
            // now set up handler
            handler = object : Handler(Looper.getMainLooper()) {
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


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Intent(this, TimerService::class.java).also { intent ->
            bindService(intent, connection, Context.BIND_AUTO_CREATE)
        }
        val start = findViewById<Button>(R.id.startButton)
        start.setOnClickListener {
            val binder = serviceBinder
            binder?.isRunning?.let { it ->
                if (!it) {
                    binder.start(10)
                    start.text = "Pause"
                } else if (binder.isRunning && !binder.paused) {
                    binder.pause()
                    start.text = "Unpause"
                } else if (binder.isRunning && binder.paused) {
                    binder.pause()
                    start.text = "Pause"
                }
            }
        }
        
        findViewById<Button>(R.id.stopButton).setOnClickListener {
            serviceBinder?.stop()
            findViewById<TextView>(R.id.textView).text = 0.toString()
            start.text = "Start"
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