package ru.oreluniver.otkrytochka

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import ru.oreluniver.otkrytochka.databinding.ActivityMainBinding

/** Единственная Activity: держит верхнюю панель, нижнее меню и контейнер для экранов-фрагментов. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupInsets()
        setupNavigation()
    }

    private fun setupNavigation() {
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        val navController = navHost.navController

        // На главных разделах стрелки «Назад» нет, на вложенных (отправка) она появляется
        val topLevelScreens = setOf(
            R.id.galleryFragment,
            R.id.editorFragment,
            R.id.holidaysFragment,
            R.id.settingsFragment
        )
        binding.toolbar.setupWithNavController(navController, AppBarConfiguration(topLevelScreens))
        binding.bottomNav.setupWithNavController(navController)

        // Повторное нажатие на вкладку возвращает к её первому экрану
        binding.bottomNav.setOnItemReselectedListener { item ->
            navController.popBackStack(item.itemId, false)
        }
    }

    /** Отступы под системные панели и клавиатуру: приложение рисуется на весь экран. */
    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            // Нижний отступ под системную навигацию BottomNavigationView добавляет сам
            view.updatePadding(bars.left, bars.top, bars.right, keyboard.bottom)
            binding.bottomNav.isVisible = !insets.isVisible(WindowInsetsCompat.Type.ime())
            insets
        }
    }
}
