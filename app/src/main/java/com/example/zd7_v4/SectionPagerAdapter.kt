package com.example.zd7_v4

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.zd7_v4.Section

class SectionsPagerAdapter(
    fragment: Fragment,
    private val sections: List<Section>
) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = sections.size

    override fun createFragment(position: Int): Fragment {
        return BooksBySectionFragment.newInstance(sections[position].id)
    }
}