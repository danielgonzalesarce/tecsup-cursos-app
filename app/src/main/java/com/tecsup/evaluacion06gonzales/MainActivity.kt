package com.tecsup.evaluacion06gonzales

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tecsup.evaluacion06gonzales.data.local.LocalApiServer
import com.tecsup.evaluacion06gonzales.di.AppModule
import com.tecsup.evaluacion06gonzales.ui.screen.CursosScreen
import com.tecsup.evaluacion06gonzales.ui.theme.Evaluacion06GonzalesTheme
import com.tecsup.evaluacion06gonzales.ui.viewmodel.CursoViewModel
import com.tecsup.evaluacion06gonzales.ui.viewmodel.CursoViewModelFactory

class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Iniciar servidor HTTP local
        LocalApiServer.startServer(this)
        
        enableEdgeToEdge()
        setContent {
            Evaluacion06GonzalesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: CursoViewModel = viewModel(
                        factory = CursoViewModelFactory(
                            AppModule.getCursoRepository(this@MainActivity)
                        )
                    )
                    CursosScreen(viewModel = viewModel)
                }
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Detener servidor HTTP local cuando la actividad se destruye
        LocalApiServer.stopServer()
    }
}