
package com.example.articleapp.ui.main

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.example.articleapp.R
import com.example.articleapp.data.repositories.ArticleRepository
import com.example.articleapp.data.repositories.auth.Auth
import com.example.articleapp.databinding.ActivityMainBinding
import com.example.articleapp.security.AuthStorage
import com.example.articleapp.ui.fragments.AboutFragment
import com.example.articleapp.ui.fragments.ArticleViewFragment
import com.example.articleapp.ui.fragments.ArticlesViewAllFragment
import com.example.articleapp.ui.fragments.ContactFragment
import com.example.articleapp.ui.fragments.DeletedArticlesFragment
import com.example.articleapp.ui.fragments.EditorFragment
import com.example.articleapp.ui.fragments.FeaturedFragment
import com.example.articleapp.ui.fragments.HomeFragment
import com.example.articleapp.ui.fragments.LoginFragment
import com.example.articleapp.ui.fragments.NewsViewAllFragment
import com.example.articleapp.ui.fragments.ProfileFragment
import com.example.articleapp.ui.fragments.SearchFragment
import com.example.articleapp.ui.fragments.WelcomeFragment
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    @Inject
    lateinit var authStorage: AuthStorage

    private var isApiLoggedIn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ArticleRepository.initialize(applicationContext)
        Auth.initialize(applicationContext)

        Log.d(TAG, "onCreate")

        lifecycleScope.launch {
            ArticleRepository.seedSampleArticlesIfNeeded()
        }

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> showTopLevel(HomeFragment())
                R.id.nav_featured -> showTopLevel(FeaturedFragment())
                R.id.nav_profile -> showTopLevel(ProfileFragment())
            }

            true
        }

        supportFragmentManager.addOnBackStackChangedListener {
            updateBottomBar()
        }

        updateBottomBar()

        lifecycleScope.launch {
            isApiLoggedIn = authStorage.isLoggedIn()

            if (isApiLoggedIn) {
                val currentUser = authStorage.getUserBasicInfo()

                currentUser.name
                    ?.takeIf { it.isNotBlank() }
                    ?.let { ArticleRepository.setProfileName(it) }
            }

            if (savedInstanceState == null) {
                showTopLevel(
                    if (isApiLoggedIn) HomeFragment()
                    else WelcomeFragment()
                )
            }

            binding.bottomNavigationView.post {
                updateBottomBar()
            }
        }
    }

    private fun updateBottomBar() {
        val visible = isApiLoggedIn &&
                supportFragmentManager.backStackEntryCount == 0

        binding.bottomNavigationView.visibility =
            if (visible) View.VISIBLE else View.GONE
    }

    private fun showTopLevel(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragmentContainerView, fragment)
            .commit()
    }

    private fun show(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragmentContainerView, fragment)
            .addToBackStack(null)
            .commit()
    }

    fun openLogIn() {
        show(LoginFragment())
    }

    fun onAuthSuccess() {
        isApiLoggedIn = true

        supportFragmentManager.popBackStack(
            null,
            FragmentManager.POP_BACK_STACK_INCLUSIVE
        )

        showTopLevel(HomeFragment())

        binding.bottomNavigationView.menu
            .findItem(R.id.nav_home)?.isChecked = true

        binding.bottomNavigationView.post {
            updateBottomBar()
        }
    }

    fun openSearch() {
        show(SearchFragment())
    }

    fun openAbout() {
        show(AboutFragment())
    }

    fun openContact() {
        show(ContactFragment())
    }

    fun openNewsViewAll() {
        show(NewsViewAllFragment())
    }

    fun openAllArticles() {
        show(ArticlesViewAllFragment())
    }

    fun openDeletedArticles() {
        show(DeletedArticlesFragment())
    }

    fun openEditor(articleId: Long?) {
        show(EditorFragment.newInstance(articleId))
    }

    fun openArticle(articleId: Long) {
        show(ArticleViewFragment.newInstance(articleId))
    }

    fun selectTab(itemId: Int) {
        binding.bottomNavigationView.selectedItemId = itemId
    }

    fun setToolbarVisible(visible: Boolean) {
        binding.toolbarMaterialToolbar.visibility =
            if (visible) View.VISIBLE else View.GONE
    }

    fun showBackArrow(show: Boolean) {
        if (show) {
            binding.toolbarMaterialToolbar.setNavigationIcon(
                R.drawable.ic_back_arrow
            )

            binding.toolbarMaterialToolbar.setNavigationOnClickListener {
                supportFragmentManager.popBackStack()
            }
        } else {
            binding.toolbarMaterialToolbar.navigationIcon = null
            binding.toolbarMaterialToolbar.setNavigationOnClickListener(null)
        }
    }

    fun signOut() {
        isApiLoggedIn = false

        lifecycleScope.launch {
            authStorage.resetToken()
            Auth.logOut()

            supportFragmentManager.popBackStack(
                null,
                FragmentManager.POP_BACK_STACK_INCLUSIVE
            )

            showTopLevel(WelcomeFragment())

            binding.bottomNavigationView.post {
                updateBottomBar()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }

    companion object {
        private const val TAG = "MainActivity"

        fun getIntent(context: Context): Intent {
            return Intent(context, MainActivity::class.java)
        }
    }
}
