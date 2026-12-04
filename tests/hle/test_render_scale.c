#include <assert.h>
#include <stdint.h>
#include <stdio.h>

#include "native/hle/render_scale.h"

int main(void)
{
    /* Exact supported values and safe fallback for invalid values. */
    assert(nc_render_scale_valid(NC_RENDER_SCALE_HALF));
    assert(nc_render_scale_valid(NC_RENDER_SCALE_1X));
    assert(nc_render_scale_valid(NC_RENDER_SCALE_2X));
    assert(nc_render_scale_valid(NC_RENDER_SCALE_3X));
    assert(nc_render_scale_valid(NC_RENDER_SCALE_4X));
    assert(nc_render_scale_normalize(0) == NC_RENDER_SCALE_1X);
    assert(nc_render_scale_normalize(3) == NC_RENDER_SCALE_1X);

    /* 0.5x surfaces must keep non-zero dimensions and round up fractions. */
    assert(nc_render_scale_extent(0, NC_RENDER_SCALE_HALF) == 1);
    assert(nc_render_scale_extent(1, NC_RENDER_SCALE_HALF) == 1);
    assert(nc_render_scale_extent(640, NC_RENDER_SCALE_HALF) == 320);
    assert(nc_render_scale_extent(480, NC_RENDER_SCALE_HALF) == 240);
    assert(nc_render_scale_extent(641, NC_RENDER_SCALE_HALF) == 321);
    assert(nc_render_scale_extent(1, NC_RENDER_SCALE_1X) == 1);
    assert(nc_render_scale_extent(320, NC_RENDER_SCALE_2X) == 640);
    assert(nc_render_scale_extent(320, NC_RENDER_SCALE_3X) == 960);
    assert(nc_render_scale_extent(320, NC_RENDER_SCALE_4X) == 1280);

    /* Viewport/rectangle edges round consistently at half scale. */
    assert(nc_render_scale_edge_floor(3, NC_RENDER_SCALE_HALF) == 1);
    assert(nc_render_scale_edge_ceil(3, NC_RENDER_SCALE_HALF) == 2);
    assert(nc_render_scale_edge_floor_i32(-3, NC_RENDER_SCALE_HALF) == -2);
    assert(nc_render_scale_edge_ceil_i32(-3, NC_RENDER_SCALE_HALF) == -1);
    assert(nc_render_scale_to_guest(79, NC_RENDER_SCALE_HALF) == 158);

    puts("render scale helpers: ok");
    return 0;
}
