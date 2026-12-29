/*
 * Zorbage: an algebraic data hierarchy for use in numeric processing.
 *
 * Copyright (c) 2016-2026 Barry DeZonia All rights reserved.
 * 
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 * 
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 * 
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or other
 * materials provided with the distribution.
 * 
 * Neither the name of the <copyright holder> nor the names of its contributors may
 * be used to endorse or promote products derived from this software without specific
 * prior written permission.
 * 
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED.
 * IN NO EVENT SHALL <COPYRIGHT HOLDER> BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
 * PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR
 * BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN
 * ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH
 * DAMAGE.
 */
package nom.bdezonia.zorbage.type.helper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test; import nom.bdezonia.zorbage.algebra.G;
import nom.bdezonia.zorbage.algebra.IndexType;
import nom.bdezonia.zorbage.sampling.IntegerIndex;
import nom.bdezonia.zorbage.type.complex.float64.ComplexFloat64GeneralTensorProductMember;
import nom.bdezonia.zorbage.type.complex.float64.ComplexFloat64Member;

/**
 * 
 * @author Barry DeZonia
 *
 */

public class TestTensors {

	@Test
	public void testTensorToNumber() {
		
		ComplexFloat64GeneralTensorProductMember t = new ComplexFloat64GeneralTensorProductMember(new IndexType[] {IndexType.CONTRAVARIANT, IndexType.COVARIANT}, new long[] {2,2}, 1,2, 3,4, 5,6, 7,8);
		
		ComplexFloat64Member tmp = new ComplexFloat64Member();
		
		TensorElementNumberBridge<ComplexFloat64Member> bridge = new TensorElementNumberBridge<ComplexFloat64Member>(t);
		
		try {
			bridge.dimension(-1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		for (int i = 0; i < 10; i++) {
			assertEquals(1, bridge.dimension(i));
			assertTrue(true);
		}
		
		assertEquals(0, bridge.numDimensions());
		
		IntegerIndex idx = new IntegerIndex(2);
		
		idx.set(0,0);
		idx.set(1,0);
		bridge.setIndex(idx);
		bridge.getV(tmp);
		assertEquals(1, tmp.r(), 0);
		assertEquals(2, tmp.i(), 0);

		idx.set(0,1);
		idx.set(1,0);
		bridge.setIndex(idx);
		bridge.getV(tmp);
		assertEquals(3, tmp.r(), 0);
		assertEquals(4, tmp.i(), 0);

		idx.set(0,0);
		idx.set(1,1);
		bridge.setIndex(idx);
		bridge.getV(tmp);
		assertEquals(5, tmp.r(), 0);
		assertEquals(6, tmp.i(), 0);

		idx.set(0,1);
		idx.set(1,1);
		bridge.setIndex(idx);
		bridge.getV(tmp);
		assertEquals(7, tmp.r(), 0);
		assertEquals(8, tmp.i(), 0);

		tmp.setR(1000);
		tmp.setI(2000);
		bridge.setV(tmp);
		tmp.setR(1);
		tmp.setI(2);
		bridge.getV(tmp);
		assertEquals(1000, tmp.r(), 0);
		assertEquals(2000, tmp.i(), 0);
	}

	@Test
	public void testTensorToRModule() {
		
		ComplexFloat64GeneralTensorProductMember t = new ComplexFloat64GeneralTensorProductMember(new IndexType[] {IndexType.CONTRAVARIANT, IndexType.COVARIANT}, new long[] {2,2}, 1,2, 3,4, 5,6, 7,8);
		
		ComplexFloat64Member tmp = new ComplexFloat64Member();
		
		TensorRModuleBridge<ComplexFloat64Member> bridge = new TensorRModuleBridge<ComplexFloat64Member>(G.CDBL, t);

		// test a 1xc matrix
		
		IntegerIndex idx = new IntegerIndex(1);
		
		idx.set(0, 0);
		bridge.setRmodule(0, idx);

		bridge.getV(0, tmp);
		assertEquals(1, tmp.r(), 0);
		assertEquals(2, tmp.i(), 0);
		
		bridge.getV(1, tmp);
		assertEquals(3, tmp.r(), 0);
		assertEquals(4, tmp.i(), 0);

		idx.set(0, 1);
		bridge.setRmodule(0, idx);

		bridge.getV(0, tmp);
		assertEquals(5, tmp.r(), 0);
		assertEquals(6, tmp.i(), 0);
		
		bridge.getV(1, tmp);
		assertEquals(7, tmp.r(), 0);
		assertEquals(8, tmp.i(), 0);

		idx.set(0, 0);
		bridge.setRmodule(1, idx);
		
		bridge.getV(0, tmp);
		assertEquals(1, tmp.r(), 0);
		assertEquals(2, tmp.i(), 0);
		
		bridge.getV(1, tmp);
		assertEquals(5, tmp.r(), 0);
		assertEquals(6, tmp.i(), 0);

		idx.set(0, 1);
		bridge.setRmodule(1, idx);

		bridge.getV(0, tmp);
		assertEquals(3, tmp.r(), 0);
		assertEquals(4, tmp.i(), 0);
		
		bridge.getV(1, tmp);
		assertEquals(7, tmp.r(), 0);
		assertEquals(8, tmp.i(), 0);

		assertEquals(2, bridge.length());
		
		assertEquals(1, bridge.numDimensions());

		try {
			bridge.dimension(-1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		assertEquals(2, bridge.dimension(0));
		for (int i = 1; i < 10; i++) {
			assertEquals(1, bridge.dimension(i));
		}
		
		try {
			bridge.alloc(-1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.alloc(0);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		assertFalse(bridge.alloc(2));
		try {
			bridge.alloc(10);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		try {
			bridge.init(-1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.init(0);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.init(1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		bridge.init(2);
		for (int i = 0; i < 2; i++) {
			tmp.setR(102);
			tmp.setI(105);
			bridge.getV(i, tmp);
			assertTrue(G.CDBL.isZero().call(tmp));
		}
		try {
			bridge.init(10);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		try {
			bridge.reshape(-1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.reshape(0);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.reshape(1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		bridge.reshape(2);
		try {
			bridge.reshape(10);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		tmp.setR(1000);
		tmp.setI(2000);
		bridge.setV(0, tmp);
		tmp.setR(1);
		tmp.setI(2);
		bridge.getV(0, tmp);
		assertEquals(1000, tmp.r(), 0);
		assertEquals(2000, tmp.i(), 0);

		tmp.setR(100);
		tmp.setI(200);
		bridge.setV(1, tmp);
		tmp.setR(1);
		tmp.setI(2);
		bridge.getV(1, tmp);
		assertEquals(100, tmp.r(), 0);
		assertEquals(200, tmp.i(), 0);

		assertEquals(t.storageType(), bridge.storageType());
	}

	@Test
	public void testTensorToMatrix() {

		ComplexFloat64GeneralTensorProductMember t = new ComplexFloat64GeneralTensorProductMember(new IndexType[] {IndexType.CONTRAVARIANT, IndexType.COVARIANT}, new long[] {2,3}, 1.0,2.0, 3.0,4.0, 5.0,6.0, 7.0,8.0, 9.0,10.0, 11.0,12.0);
		
		ComplexFloat64Member tmp = new ComplexFloat64Member();
		
		TensorMatrixBridge<ComplexFloat64Member> bridge = new TensorMatrixBridge<ComplexFloat64Member>(G.CDBL, t);

		assertEquals(2, bridge.numDimensions());
		
		assertEquals(2, bridge.cols());
		assertEquals(3, bridge.rows());

		bridge.setMatrix(1, 0, new IntegerIndex(0));

		bridge.getV(0, 0, tmp);
		assertEquals(1, tmp.r(), 0);
		assertEquals(2, tmp.i(), 0);
		
		bridge.getV(0, 1, tmp);
		assertEquals(3, tmp.r(), 0);
		assertEquals(4, tmp.i(), 0);
		
		bridge.getV(1, 0, tmp);
		assertEquals(5, tmp.r(), 0);
		assertEquals(6, tmp.i(), 0);
		
		bridge.getV(1, 1, tmp);
		assertEquals(7, tmp.r(), 0);
		assertEquals(8, tmp.i(), 0);
		
		bridge.setMatrix(0, 1, new IntegerIndex(0));

		bridge.getV(0, 0, tmp);
		assertEquals(1, tmp.r(), 0);
		assertEquals(2, tmp.i(), 0);
		
		bridge.getV(0, 1, tmp);
		assertEquals(5, tmp.r(), 0);
		assertEquals(6, tmp.i(), 0);
		
		bridge.getV(1, 0, tmp);
		assertEquals(3, tmp.r(), 0);
		assertEquals(4, tmp.i(), 0);
		
		bridge.getV(1, 1, tmp);
		assertEquals(7, tmp.r(), 0);
		assertEquals(8, tmp.i(), 0);
		
		try {
			bridge.dimension(-1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		assertEquals(3, bridge.dimension(0));
		assertEquals(2, bridge.dimension(1));
		for (int i = 2; i < 10; i++) {
			assertEquals(1, bridge.dimension(i));
			assertTrue(true);
		}
		
		try {
			bridge.alloc(-1,-1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		try {
			bridge.alloc(0,0);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		try {
			bridge.alloc(1,1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		// this one should succeed
		assertFalse(bridge.alloc(2,3));
		
		try {
			bridge.alloc(5,5);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		try {
			bridge.init(-1,-1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		try {
			bridge.init(0,0);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		try {
			bridge.init(1,1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		// this one should succeed
		bridge.init(2,3);
		for (int r = 0; r < 2; r++) {
			for (int c = 0; c < 2; c++) {
				tmp.setR(123);
				tmp.setI(456);
				bridge.getV(r, c, tmp);
				assertTrue(G.CDBL.isZero().call(tmp));
			}
		}

		try {
			bridge.init(5,5);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		try {
			bridge.reshape(-1,-1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		try {
			bridge.reshape(0,0);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		try {
			bridge.reshape(1,1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		try {
			bridge.reshape(2,2);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		// this one should succeed
		bridge.reshape(2,3);
		
		try {
			bridge.reshape(3,4);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		assertEquals(t.storageType(), bridge.storageType());
		
		tmp.setR(103);
		tmp.setI(109);
		bridge.setV(0, 0, tmp);
		tmp.setR(0);
		tmp.setI(0);
		bridge.getV(0, 0, tmp);
		assertEquals(103,  tmp.r(), 0);
		assertEquals(109,  tmp.i(), 0);
	}

	@Test
	public void testTensorToSubTensor() {

		ComplexFloat64GeneralTensorProductMember t = new ComplexFloat64GeneralTensorProductMember(new IndexType[] {IndexType.CONTRAVARIANT, IndexType.COVARIANT}, new long[] {2,3}, 1.0,2.0, 3.0,4.0, 5.0,6.0, 7.0,8.0, 9.0,10.0, 11.0,12.0);
		
		ComplexFloat64Member tmp = new ComplexFloat64Member();
		
		ComplexFloat64Member tmp2 = new ComplexFloat64Member();
		
		SubTensorBridge<ComplexFloat64Member> bridge = new SubTensorBridge<ComplexFloat64Member>(G.CDBL, t, new int[] {0}, new long[] {1});

		IntegerIndex idx = new IntegerIndex(1);
		
		IntegerIndex idx2 = new IntegerIndex(2);

		//assertEquals(2, bridge.dimension());
		try {
			bridge.dimension(-1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		// this seems nonintuitive
		assertEquals(2, bridge.dimension(0));
		// this exceptions out which also seems nonintuitive
		for (int i = 1; i < 10; i++) {
			try {
				bridge.dimension(i);
				fail();
			} catch (IllegalArgumentException e) {
				assertTrue(true);
			}
		}
		
		idx2.set(0, 0);
		idx2.set(1, 0);
		bridge.setDims(new int[] {0}, new long[] {0}, new long[] {0});
		idx.set(0,0);

		bridge.getV(idx, tmp);
		t.getV(idx2, tmp2);
		
		assertTrue(G.CDBL.isEqual().call(tmp, tmp2));
		
		idx2.set(0, 1);
		idx2.set(1, 0);
		bridge.setDims(new int[] {0}, new long[] {1}, new long[] {0});
		idx.set(0,0);
		
		bridge.getV(idx, tmp);
		t.getV(idx2, tmp2);
		
		assertTrue(G.CDBL.isEqual().call(tmp, tmp2));
		
		idx2.set(0, 0);
		idx2.set(1, 1);
		bridge.setDims(new int[] {1}, new long[] {1}, new long[] {0});
		idx.set(0,0);
		
		bridge.getV(idx, tmp);
		t.getV(idx2, tmp2);
		
		assertTrue(G.CDBL.isEqual().call(tmp, tmp2));
		
		idx2.set(0, 1);
		idx2.set(1, 1);
		bridge.setDims(new int[] {1}, new long[] {1}, new long[] {1});
		idx.set(0,0);  // 0,1 works but is nonsensical
		
		bridge.getV(idx, tmp);
		t.getV(idx2, tmp2);
		
		assertTrue(G.CDBL.isEqual().call(tmp, tmp2));

		assertEquals(1, bridge.numDimensions());
		
		try {
			bridge.alloc(new long[] {-1});
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.alloc(new long[] {0});
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.alloc(new long[] {1});
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		assertFalse(bridge.alloc(new long[] {2}));
		try {
			bridge.alloc(new long[] {4});
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.alloc(new long[] {1,1});
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		try {
			bridge.init(new long[] {-1});
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.init(new long[] {0});
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.init(new long[] {1});
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		bridge.init(new long[] {2});
		idx.set(0, 0);
		tmp.setR(104);
		tmp.setI(105);
		bridge.getV(idx, tmp);
		assertTrue(G.CDBL.isZero().call(tmp));
		idx.set(0, 1);
		tmp.setR(104);
		tmp.setI(105);
		bridge.getV(idx, tmp);
		assertTrue(G.CDBL.isZero().call(tmp));
		try {
			bridge.init(new long[] {4});
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.init(new long[] {2, 2});
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		
		idx.set(0,0);
		tmp.setR(104);
		tmp.setI(105);
		bridge.getV(idx, tmp);
		assertTrue(G.CDBL.isZero().call(tmp));
		
		idx.set(0, 0);
		tmp.setR(101);
		tmp.setI(102);
		bridge.setV(idx, tmp);
		tmp.setR(-1);
		tmp.setI(-1);
		bridge.getV(idx, tmp);
		assertEquals(101, tmp.r(), 0);
		assertEquals(102, tmp.i(), 0);
		
		assertEquals(1, bridge.rank());
		assertEquals(0, bridge.upperRank());
		assertEquals(1, bridge.lowerRank());
		assertFalse(bridge.indexIsUpper(0));
		assertTrue(bridge.indexIsLower(0));
		try {
			assertFalse(bridge.indexIsUpper(1));
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			assertFalse(bridge.indexIsLower(1));
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		assertEquals(t.storageType(), bridge.storageType());
	}

	private ComplexFloat64GeneralTensorProductMember make3DTensor() {

		ComplexFloat64GeneralTensorProductMember t = new ComplexFloat64GeneralTensorProductMember(
			new IndexType[] { IndexType.CONTRAVARIANT, IndexType.COVARIANT, IndexType.CONTRAVARIANT },
			new long[] { 2, 3, 4 });

		IntegerIndex idx = new IntegerIndex(3);
		ComplexFloat64Member val = new ComplexFloat64Member();
		for (long x = 0; x < 2; x++) {
			for (long y = 0; y < 3; y++) {
				for (long z = 0; z < 4; z++) {
					idx.set(0, x);
					idx.set(1, y);
					idx.set(2, z);
					double v = 100 * x + 10 * y + z + 1;
					val.setR(v);
					val.setI(-v);
					t.setV(idx, val);
				}
			}
		}

		return t;
	}

	@Test
	public void testSubTensor3DTo2DSlices() {

		ComplexFloat64GeneralTensorProductMember t = make3DTensor();
		ComplexFloat64Member tmp = new ComplexFloat64Member();
		ComplexFloat64Member tmp2 = new ComplexFloat64Member();
		IntegerIndex idx2 = new IntegerIndex(2);
		IntegerIndex idx3 = new IntegerIndex(3);
		long[] shape = new long[2];
		IndexType[] types = new IndexType[2];

		int[][] sliceOrders = new int[][] {
			{ 0, 1 },
			{ 1, 0 },
			{ 0, 2 },
			{ 2, 0 },
			{ 1, 2 },
			{ 2, 1 }
		};
		int[] fixedAxes = new int[] { 2, 2, 1, 1, 0, 0 };

		SubTensorBridge<ComplexFloat64Member> bridge =
			new SubTensorBridge<ComplexFloat64Member>(G.CDBL, t, new int[] { 0, 1 }, new long[] { 0 });

		for (int s = 0; s < sliceOrders.length; s++) {
			int d0 = sliceOrders[s][0];
			int d1 = sliceOrders[s][1];
			int fixedAxis = fixedAxes[s];
			long fixedSize = t.axisSize(fixedAxis);

			for (long f = 0; f < fixedSize; f++) {
				bridge.setDims(new int[] { d0, d1 }, new long[] { 0, 0 }, new long[] { f });

				assertEquals(2, bridge.rank());
				assertEquals(2, bridge.numDimensions());
				assertEquals(t.axisSize(d0), bridge.axisSize(0));
				assertEquals(t.axisSize(d1), bridge.axisSize(1));
				assertEquals(t.axisSize(d0), bridge.dimension(0));
				assertEquals(t.axisSize(d1), bridge.dimension(1));
				assertEquals(t.axisSize(d0) * t.axisSize(d1), bridge.numElements());

				bridge.shape(shape);
				assertEquals(t.axisSize(d0), shape[0]);
				assertEquals(t.axisSize(d1), shape[1]);

				assertEquals(t.indexType(d0), bridge.indexType(0));
				assertEquals(t.indexType(d1), bridge.indexType(1));
				bridge.indexTypes(types);
				assertEquals(t.indexType(d0), types[0]);
				assertEquals(t.indexType(d1), types[1]);

				int expectedUpper = (t.indexIsUpper(d0) ? 1 : 0) + (t.indexIsUpper(d1) ? 1 : 0);
				int expectedLower = (t.indexIsLower(d0) ? 1 : 0) + (t.indexIsLower(d1) ? 1 : 0);
				assertEquals(expectedUpper, bridge.upperRank());
				assertEquals(expectedLower, bridge.lowerRank());

				for (long a = 0; a < bridge.axisSize(0); a++) {
					for (long b = 0; b < bridge.axisSize(1); b++) {
						idx2.set(0, a);
						idx2.set(1, b);
						bridge.getV(idx2, tmp);

						idx3.set(d0, a);
						idx3.set(d1, b);
						idx3.set(fixedAxis, f);
						t.getV(idx3, tmp2);

						assertTrue(G.CDBL.isEqual().call(tmp, tmp2));
					}
				}
			}
		}

		// verify writes through a reversed slice {2, 0} with fixed axis 1 = 2
		bridge.setDims(new int[] { 2, 0 }, new long[] { 0, 0 }, new long[] { 2 });
		idx2.set(0, 3);
		idx2.set(1, 1);
		tmp.setR(999);
		tmp.setI(-888);
		bridge.setV(idx2, tmp);

		idx3.set(0, 1);
		idx3.set(1, 2);
		idx3.set(2, 3);
		t.getV(idx3, tmp2);
		assertEquals(999, tmp2.r(), 0);
		assertEquals(-888, tmp2.i(), 0);
	}

	@Test
	public void testSubTensor3DTo2DWithOffsetsAndInit() {

		ComplexFloat64GeneralTensorProductMember t = make3DTensor();
		ComplexFloat64Member tmp = new ComplexFloat64Member();
		ComplexFloat64Member tmp2 = new ComplexFloat64Member();
		IntegerIndex idx2 = new IntegerIndex(2);
		IntegerIndex idx3 = new IntegerIndex(3);

		// reversed slice {2, 1} with offsets {1, 1} and fixed axis 0 = 1 -> shape {3, 2}
		SubTensorBridge<ComplexFloat64Member> bridge =
			new SubTensorBridge<ComplexFloat64Member>(G.CDBL, t, new int[] { 2, 1 }, new long[] { 1 });
		bridge.setDims(new int[] { 2, 1 }, new long[] { 1, 1 }, new long[] { 1 });

		assertEquals(3, bridge.axisSize(0));
		assertEquals(2, bridge.axisSize(1));
		assertEquals(3, bridge.dimension(0));
		assertEquals(2, bridge.dimension(1));
		assertEquals(6, bridge.numElements());

		for (long a = 0; a < 3; a++) {
			for (long b = 0; b < 2; b++) {
				idx2.set(0, a);
				idx2.set(1, b);
				bridge.getV(idx2, tmp);

				idx3.set(0, 1);
				idx3.set(1, b + 1);
				idx3.set(2, a + 1);
				t.getV(idx3, tmp2);

				assertTrue(G.CDBL.isEqual().call(tmp, tmp2));
			}
		}

		// negative subtensor index must throw even with positive rangingOffset
		idx2.set(0, -1);
		idx2.set(1, 0);
		try {
			bridge.getV(idx2, tmp);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.setV(idx2, tmp);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		// index >= axisSize must throw
		idx2.set(0, 3);
		idx2.set(1, 0);
		try {
			bridge.getV(idx2, tmp);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.setV(idx2, tmp);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		// alloc with dims and indexTypes
		IndexType[] validTypes = new IndexType[] { IndexType.CONTRAVARIANT, IndexType.COVARIANT };
		IndexType[] wrongTypes = new IndexType[] { IndexType.COVARIANT, IndexType.COVARIANT };
		assertFalse(bridge.alloc(new long[] { 3, 2 }));
		assertFalse(bridge.alloc(new long[] { 3, 2 }, null));
		assertFalse(bridge.alloc(new long[] { 3, 2 }, validTypes));

		try {
			bridge.alloc(new long[] { 3, 2 }, wrongTypes);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.alloc(new long[] { 2, 2 }, validTypes);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.alloc(new long[0], new IndexType[0]);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.alloc(new long[] { 3, 2 }, new IndexType[] { IndexType.CONTRAVARIANT });
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		// init(dims, indexTypes) must zero ONLY the offset subtensor and leave outside elements intact
		bridge.init(new long[] { 3, 2 }, validTypes);

		for (long x = 0; x < 2; x++) {
			for (long y = 0; y < 3; y++) {
				for (long z = 0; z < 4; z++) {
					idx3.set(0, x);
					idx3.set(1, y);
					idx3.set(2, z);
					t.getV(idx3, tmp);
					boolean insideSlice = (x == 1) && (y >= 1) && (z >= 1);
					if (insideSlice) {
						assertTrue(G.CDBL.isZero().call(tmp));
					}
					else {
						double expected = 100 * x + 10 * y + z + 1;
						assertEquals(expected, tmp.r(), 0);
						assertEquals(-expected, tmp.i(), 0);
					}
				}
			}
		}
	}

	@Test
	public void testSubTensor3DTo1DAnd0DSlices() {

		ComplexFloat64GeneralTensorProductMember t = make3DTensor();
		ComplexFloat64Member tmp = new ComplexFloat64Member();
		ComplexFloat64Member tmp2 = new ComplexFloat64Member();
		IntegerIndex idx1 = new IntegerIndex(1);
		IntegerIndex idx3 = new IntegerIndex(3);

		// 3D -> 1D slice along axis 0 with fixed axes (1, 2) = (2, 3)
		SubTensorBridge<ComplexFloat64Member> bridge1d =
			new SubTensorBridge<ComplexFloat64Member>(G.CDBL, t, new int[] { 0 }, new long[] { 2, 3 });
		assertEquals(2, bridge1d.axisSize(0));
		assertEquals(2, bridge1d.dimension(0));
		assertEquals(2, bridge1d.numElements());
		for (long x = 0; x < 2; x++) {
			idx1.set(0, x);
			bridge1d.getV(idx1, tmp);
			idx3.set(0, x);
			idx3.set(1, 2);
			idx3.set(2, 3);
			t.getV(idx3, tmp2);
			assertTrue(G.CDBL.isEqual().call(tmp, tmp2));
		}

		// 3D -> 1D slice along axis 2 with offset 1 and fixed axes (0, 1) = (1, 2)
		bridge1d.setDims(new int[] { 2 }, new long[] { 1 }, new long[] { 1, 2 });
		assertEquals(3, bridge1d.axisSize(0));
		assertEquals(3, bridge1d.dimension(0));
		assertEquals(3, bridge1d.numElements());
		for (long z = 0; z < 3; z++) {
			idx1.set(0, z);
			bridge1d.getV(idx1, tmp);
			idx3.set(0, 1);
			idx3.set(1, 2);
			idx3.set(2, z + 1);
			t.getV(idx3, tmp2);
			assertTrue(G.CDBL.isEqual().call(tmp, tmp2));
		}

		// 3D -> 0D scalar slice at (1, 2, 3)
		SubTensorBridge<ComplexFloat64Member> bridge0d =
			new SubTensorBridge<ComplexFloat64Member>(G.CDBL, t, new int[0], new long[] { 1, 2, 3 });
		assertEquals(0, bridge0d.rank());
		assertEquals(0, bridge0d.numDimensions());
		assertEquals(0, bridge0d.upperRank());
		assertEquals(0, bridge0d.lowerRank());
		assertEquals(1, bridge0d.numElements());

		IntegerIndex idx0 = new IntegerIndex(0);
		bridge0d.getV(idx0, tmp);
		assertEquals(124, tmp.r(), 0);
		assertEquals(-124, tmp.i(), 0);

		tmp.setR(777);
		tmp.setI(-666);
		bridge0d.setV(idx0, tmp);
		idx3.set(0, 1);
		idx3.set(1, 2);
		idx3.set(2, 3);
		t.getV(idx3, tmp2);
		assertEquals(777, tmp2.r(), 0);
		assertEquals(-666, tmp2.i(), 0);

		assertFalse(bridge0d.alloc(new long[0]));
		assertFalse(bridge0d.alloc(new long[0], new IndexType[0]));
		bridge0d.init(new long[0], new IndexType[0]);
		bridge0d.getV(idx0, tmp);
		assertTrue(G.CDBL.isZero().call(tmp));

		// neighboring element must still be untouched
		idx3.set(2, 2);
		t.getV(idx3, tmp2);
		assertEquals(123, tmp2.r(), 0);
	}

	@Test
	public void testSubTensor4DTo2DAndNested() {

		ComplexFloat64GeneralTensorProductMember t = new ComplexFloat64GeneralTensorProductMember(
			new IndexType[] { IndexType.CONTRAVARIANT, IndexType.COVARIANT, IndexType.COVARIANT, IndexType.CONTRAVARIANT },
			new long[] { 2, 3, 4, 5 });
		IntegerIndex idx4 = new IntegerIndex(4);
		ComplexFloat64Member val = new ComplexFloat64Member();
		for (long a = 0; a < 2; a++) {
			for (long b = 0; b < 3; b++) {
				for (long c = 0; c < 4; c++) {
					for (long d = 0; d < 5; d++) {
						idx4.set(0, a);
						idx4.set(1, b);
						idx4.set(2, c);
						idx4.set(3, d);
						double v = 1000 * a + 100 * b + 10 * c + d + 1;
						val.setR(v);
						val.setI(-v);
						t.setV(idx4, val);
					}
				}
			}
		}

		// 4D -> 2D reversed offset slice {3, 1} with offsets {2, 1}, fixed axes (0, 2) = (1, 3) -> shape {3, 2}
		SubTensorBridge<ComplexFloat64Member> bridge =
			new SubTensorBridge<ComplexFloat64Member>(G.CDBL, t, new int[] { 3, 1 }, new long[] { 1, 3 });
		bridge.setDims(new int[] { 3, 1 }, new long[] { 2, 1 }, new long[] { 1, 3 });

		assertEquals(3, bridge.axisSize(0));
		assertEquals(2, bridge.axisSize(1));
		assertEquals(3, bridge.dimension(0));
		assertEquals(2, bridge.dimension(1));
		assertEquals(6, bridge.numElements());
		assertEquals(IndexType.CONTRAVARIANT, bridge.indexType(0));
		assertEquals(IndexType.COVARIANT, bridge.indexType(1));

		IntegerIndex idx2 = new IntegerIndex(2);
		ComplexFloat64Member tmp = new ComplexFloat64Member();
		ComplexFloat64Member tmp2 = new ComplexFloat64Member();
		for (long i = 0; i < 3; i++) {
			for (long j = 0; j < 2; j++) {
				idx2.set(0, i);
				idx2.set(1, j);
				bridge.getV(idx2, tmp);

				idx4.set(0, 1);
				idx4.set(1, j + 1);
				idx4.set(2, 3);
				idx4.set(3, i + 2);
				t.getV(idx4, tmp2);

				assertTrue(G.CDBL.isEqual().call(tmp, tmp2));
			}
		}

		// Nested SubTensorBridge: 4D -> 3D ({3, 2, 0}, fixed axis 1 = 2) -> 2D ({2, 0}, offsets {1, 1}, fixed inner axis 1 = 3)
		SubTensorBridge<ComplexFloat64Member> inner =
			new SubTensorBridge<ComplexFloat64Member>(G.CDBL, t, new int[] { 3, 2, 0 }, new long[] { 2 });
		SubTensorBridge<ComplexFloat64Member> outer =
			new SubTensorBridge<ComplexFloat64Member>(G.CDBL, inner, new int[] { 2, 0 }, new long[] { 3 });
		outer.setDims(new int[] { 2, 0 }, new long[] { 1, 1 }, new long[] { 3 });

		// outer axis 0 -> inner axis 2 (parent axis 0, size 2) offset 1 -> size 1 (parent axis 0 = 1)
		// outer axis 1 -> inner axis 0 (parent axis 3, size 5) offset 1 -> size 4 (parent axis 3 = j + 1)
		// inner axis 1 fixed at 3 -> parent axis 2 = 3; inner fixed parent axis 1 = 2
		assertEquals(1, outer.axisSize(0));
		assertEquals(4, outer.axisSize(1));
		for (long j = 0; j < 4; j++) {
			idx2.set(0, 0);
			idx2.set(1, j);
			outer.getV(idx2, tmp);

			idx4.set(0, 1);
			idx4.set(1, 2);
			idx4.set(2, 3);
			idx4.set(3, j + 1);
			t.getV(idx4, tmp2);

			assertTrue(G.CDBL.isEqual().call(tmp, tmp2));
		}
	}

	@Test
	public void testSubTensorValidationErrors() {

		// Non-cubic {4, 2}: axis 0 is larger than axis 1
		ComplexFloat64GeneralTensorProductMember t = new ComplexFloat64GeneralTensorProductMember(
			new IndexType[] { IndexType.CONTRAVARIANT, IndexType.COVARIANT },
			new long[] { 4, 2 });

		// fixedDimValue 2 on axis 1 (size 2) must be rejected even though 2 < axisSize(0)
		try {
			new SubTensorBridge<ComplexFloat64Member>(G.CDBL, t, new int[] { 0 }, new long[] { 2 });
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		// fixedDimValue 3 on axis 0 (size 4) must be accepted when rangingDim is {1}
		SubTensorBridge<ComplexFloat64Member> bridge =
			new SubTensorBridge<ComplexFloat64Member>(G.CDBL, t, new int[] { 1 }, new long[] { 3 });
		assertEquals(2, bridge.axisSize(0));

		// negative rangingOffset rejected
		try {
			bridge.setDims(new int[] { 1 }, new long[] { -1 }, new long[] { 3 });
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		// rangingOffset >= axisSize rejected
		try {
			bridge.setDims(new int[] { 1 }, new long[] { 2 }, new long[] { 3 });
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		// changing rank in setDims rejected
		try {
			bridge.setDims(new int[] { 0, 1 }, new long[] { 0, 0 }, new long[0]);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		// mismatched rangingDims / rangingOffsets lengths rejected
		try {
			bridge.setDims(new int[] { 1 }, new long[] { 0, 0 }, new long[] { 3 });
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		// repeated rangingDim rejected
		try {
			new SubTensorBridge<ComplexFloat64Member>(G.CDBL, t, new int[] { 0, 0 }, new long[0]);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		// out-of-bounds rangingDim rejected
		try {
			new SubTensorBridge<ComplexFloat64Member>(G.CDBL, t, new int[] { 2 }, new long[] { 0 });
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		// out-of-bounds axisSize, indexType, mismatched shape/indexTypes arrays
		try {
			bridge.axisSize(-1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.axisSize(1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.indexType(-1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.indexType(1);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.shape(new long[2]);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}
		try {
			bridge.indexTypes(new IndexType[2]);
			fail();
		} catch (IllegalArgumentException e) {
			assertTrue(true);
		}

		// verify bridge retained its valid state after failed setDims calls
		assertEquals(2, bridge.axisSize(0));
		assertEquals(IndexType.COVARIANT, bridge.indexType(0));
	}
}
