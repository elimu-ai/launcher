package ai.elimu.launcher.ui

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class SectionPagerAdapter(
    activity: AppCompatActivity) : FragmentStateAdapter(activity) {

    override fun createFragment(position: Int): Fragment {
        return PlaceHolderFragment.newInstance(position + 1)
    }

    override fun getItemCount(): Int {
        return PAGE_COUNT
    }

    companion object {
        const val PAGE_COUNT = 4
    }
}