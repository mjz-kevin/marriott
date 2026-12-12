package com.marriott.mrt.bonvoy_components.composables

import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class CarouselIndicatorTest {

    @Test
    fun calculateIndicatorPositionForCarouselTest() {
        assertThat(calculateIndicatorPositionForCarousel(0, 4, 2)).isEqualTo(0)
        assertThat(calculateIndicatorPositionForCarousel(1, 4, 2)).isEqualTo(0)
        assertThat(calculateIndicatorPositionForCarousel(2, 4, 2)).isEqualTo(1)
        assertThat(calculateIndicatorPositionForCarousel(3, 4, 2)).isEqualTo(1)

        assertThat(calculateIndicatorPositionForCarousel(0, 4, 3)).isEqualTo(0)
        assertThat(calculateIndicatorPositionForCarousel(1, 4, 3)).isEqualTo(1)
        assertThat(calculateIndicatorPositionForCarousel(2, 4, 3)).isEqualTo(1)
        assertThat(calculateIndicatorPositionForCarousel(3, 4, 3)).isEqualTo(2)

        assertThat(calculateIndicatorPositionForCarousel(0, 4, 4)).isEqualTo(0)
        assertThat(calculateIndicatorPositionForCarousel(1, 4, 4)).isEqualTo(1)
        assertThat(calculateIndicatorPositionForCarousel(2, 4, 4)).isEqualTo(2)
        assertThat(calculateIndicatorPositionForCarousel(3, 4, 4)).isEqualTo(3)

        assertThat(calculateIndicatorPositionForCarousel(0, 10, 4)).isEqualTo(0)
        assertThat(calculateIndicatorPositionForCarousel(1, 10, 4)).isEqualTo(1)
        assertThat(calculateIndicatorPositionForCarousel(2, 10, 4)).isEqualTo(1)
        assertThat(calculateIndicatorPositionForCarousel(3, 10, 4)).isEqualTo(1)
        assertThat(calculateIndicatorPositionForCarousel(4, 10, 4)).isEqualTo(1)
        assertThat(calculateIndicatorPositionForCarousel(5, 10, 4)).isEqualTo(2)
        assertThat(calculateIndicatorPositionForCarousel(6, 10, 4)).isEqualTo(2)
        assertThat(calculateIndicatorPositionForCarousel(7, 10, 4)).isEqualTo(2)
        assertThat(calculateIndicatorPositionForCarousel(8, 10, 4)).isEqualTo(2)
        assertThat(calculateIndicatorPositionForCarousel(9, 10, 4)).isEqualTo(3)

        assertThat(calculateIndicatorPositionForCarousel(0, 10, 5)).isEqualTo(0)
        assertThat(calculateIndicatorPositionForCarousel(1, 10, 5)).isEqualTo(1)
        assertThat(calculateIndicatorPositionForCarousel(2, 10, 5)).isEqualTo(2)
        assertThat(calculateIndicatorPositionForCarousel(3, 10, 5)).isEqualTo(2)
        assertThat(calculateIndicatorPositionForCarousel(4, 10, 5)).isEqualTo(2)
        assertThat(calculateIndicatorPositionForCarousel(5, 10, 5)).isEqualTo(2)
        assertThat(calculateIndicatorPositionForCarousel(6, 10, 5)).isEqualTo(2)
        assertThat(calculateIndicatorPositionForCarousel(7, 10, 5)).isEqualTo(2)
        assertThat(calculateIndicatorPositionForCarousel(8, 10, 5)).isEqualTo(3)
        assertThat(calculateIndicatorPositionForCarousel(9, 10, 5)).isEqualTo(4)
    }
}