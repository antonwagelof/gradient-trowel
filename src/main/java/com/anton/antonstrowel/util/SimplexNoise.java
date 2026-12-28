package com.anton.antonstrowel.util;

/**
 * Deterministisk 3D Simplex Noise (0.0 till 1.0) för organisk blocktexturering.
 */
public final class SimplexNoise {
	private static final double F3 = 1.0 / 3.0;
	private static final double G3 = 1.0 / 6.0;

	private static final int[][] GRAD3 = {
		{1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0},
		{1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1},
		{0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1}
	};

	private SimplexNoise() {
	}

	public static double noise3D(double xin, double yin, double zin, int seed) {
		int[] perm = buildPerm(seed);
		double s = (xin + yin + zin) * F3;
		int i = fastFloor(xin + s);
		int j = fastFloor(yin + s);
		int k = fastFloor(zin + s);
		double t = (i + j + k) * G3;
		double x0 = xin - (i - t);
		double y0 = yin - (j - t);
		double z0 = zin - (k - t);

		int i1, j1, k1, i2, j2, k2;
		if (x0 >= y0) {
			if (y0 >= z0) {
				i1 = 1; j1 = 0; k1 = 0; i2 = 1; j2 = 1; k2 = 0;
			} else if (x0 >= z0) {
				i1 = 1; j1 = 0; k1 = 0; i2 = 1; j2 = 0; k2 = 1;
			} else {
				i1 = 0; j1 = 0; k1 = 1; i2 = 1; j2 = 0; k2 = 1;
			}
		} else {
			if (y0 < z0) {
				i1 = 0; j1 = 0; k1 = 1; i2 = 0; j2 = 1; k2 = 1;
			} else if (x0 < z0) {
				i1 = 0; j1 = 1; k1 = 0; i2 = 0; j2 = 1; k2 = 1;
			} else {
				i1 = 0; j1 = 1; k1 = 0; i2 = 1; j2 = 1; k2 = 0;
			}
		}

		double x1 = x0 - i1 + G3;
		double y1 = y0 - j1 + G3;
		double z1 = z0 - k1 + G3;
		double x2 = x0 - i2 + 2.0 * G3;
		double y2 = y0 - j2 + 2.0 * G3;
		double z2 = z0 - k2 + 2.0 * G3;
		double x3 = x0 - 1.0 + 3.0 * G3;
		double y3 = y0 - 1.0 + 3.0 * G3;
		double z3 = z0 - 1.0 + 3.0 * G3;

		int ii = i & 255;
		int jj = j & 255;
		int kk = k & 255;
		int gi0 = perm[ii + perm[jj + perm[kk]]] % 12;
		int gi1 = perm[ii + i1 + perm[jj + j1 + perm[kk + k1]]] % 12;
		int gi2 = perm[ii + i2 + perm[jj + j2 + perm[kk + k2]]] % 12;
		int gi3 = perm[ii + 1 + perm[jj + 1 + perm[kk + 1]]] % 12;

		double n0 = cornerContribution(x0, y0, z0, GRAD3[gi0]);
		double n1 = cornerContribution(x1, y1, z1, GRAD3[gi1]);
		double n2 = cornerContribution(x2, y2, z2, GRAD3[gi2]);
		double n3 = cornerContribution(x3, y3, z3, GRAD3[gi3]);

		double raw = 0.5 + 16.0 * (n0 + n1 + n2 + n3);
		return Math.max(0.0, Math.min(1.0, raw));
	}

	public static double hash01(int x, int y, int z, int seed) {
		int n = x * 374761393 + y * 668265263 + z * 1442695041 + seed * 1274126177;
		n = (n ^ (n >>> 13)) * 1274126177;
		long unsigned = (n ^ (n >>> 16)) & 0xFFFFFFFFL;
		return unsigned / 4294967295.0;
	}

	private static double cornerContribution(double x, double y, double z, int[] grad) {
		double t = 0.6 - x * x - y * y - z * z;
		if (t < 0.0) {
			return 0.0;
		}
		t *= t;
		return t * t * (grad[0] * x + grad[1] * y + grad[2] * z);
	}

	private static int fastFloor(double v) {
		int i = (int) v;
		return v < i ? i - 1 : i;
	}

	private static int[] buildPerm(int seed) {
		int[] p = new int[256];
		for (int i = 0; i < 256; i++) {
			p[i] = i;
		}
		int s = seed;
		for (int i = 255; i > 0; i--) {
			s = s * 1664525 + 1013904223;
			int j = Math.floorMod(s, i + 1);
			int tmp = p[i];
			p[i] = p[j];
			p[j] = tmp;
		}
		int[] perm = new int[512];
		for (int i = 0; i < 512; i++) {
			perm[i] = p[i & 255];
		}
		return perm;
	}
}
