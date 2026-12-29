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

import nom.bdezonia.zorbage.sampling.IntegerIndex;
import nom.bdezonia.zorbage.sampling.SamplingIterator;
import nom.bdezonia.zorbage.algebra.Algebra;
import nom.bdezonia.zorbage.algebra.IndexType;
import nom.bdezonia.zorbage.algebra.StorageConstruction;
import nom.bdezonia.zorbage.algebra.TensorMember;
import nom.bdezonia.zorbage.algorithm.GridIterator;

/**
 * 
 * @author Barry DeZonia
 *
 */
public class SubTensorBridge<U> implements TensorMember<U> {

	private final TensorMember<U> tensor;
	private final int[] rangingDims;
	private final long[] rangingOffsets;
	private final U zero;
	private final IntegerIndex index;

	public SubTensorBridge(Algebra<?,U> algebra, TensorMember<U> tensor, int[] rangingDims, long[] fixedDimValues) {
		this.tensor = tensor;
		this.zero = algebra.construct();
		this.index = new IntegerIndex(tensor.rank());
		this.rangingDims = new int[rangingDims.length];
		this.rangingOffsets = new long[rangingDims.length];
		setDims(rangingDims, rangingOffsets, fixedDimValues);
	}

	private int findRangingIndex(int[] rangingDims, int dim) {
		for (int i = 0; i < rangingDims.length; i++) {
			if (rangingDims[i] == dim)
				return i;
		}
		return -1;
	}
	
	// checks subdims fit inside given tensor

	private void checkDims(int[] rangingDims, long[] rangingOffsets, long[] fixedDimValues) {
		if (rangingDims.length != this.rangingDims.length)
			throw new IllegalArgumentException("subtensor rank cannot be changed");
		if (rangingDims.length != rangingOffsets.length)
			throw new IllegalArgumentException("ranging parameters do not match in length");
		if (rangingDims.length + fixedDimValues.length != tensor.rank())
			throw new IllegalArgumentException("subtensor dims don't fit within parent tensor");
		for (int i = 0; i < rangingDims.length; i++) {
			if (rangingDims[i] < 0 || rangingDims[i] >= tensor.rank())
				throw new IllegalArgumentException("rangingDim["+i+"] is out of parent tensor's bounds");
			for (int j = 0; j < i; j++) {
				if (rangingDims[i] == rangingDims[j])
					throw new IllegalArgumentException("subtensor repeats a ranging dimension of the parent tensor");
			}
			if (rangingOffsets[i] < 0 || rangingOffsets[i] >= tensor.axisSize(rangingDims[i]))
				throw new IllegalArgumentException("rangingOffset["+i+"] is out of parent tensor's bounds");
		}
		int fIdx = 0;
		for (int d = 0; d < tensor.rank(); d++) {
			if (findRangingIndex(rangingDims, d) < 0) {
				if (fixedDimValues[fIdx] < 0 || fixedDimValues[fIdx] >= tensor.axisSize(d))
					throw new IllegalArgumentException("fixedDim["+fIdx+"] is out of parent tensor's bounds");
				fIdx++;
			}
		}
	}
	
	public void setDims(int[] rangingDims, long[] rangingOffsets, long[] fixedDimValues) {
		checkDims(rangingDims, rangingOffsets, fixedDimValues);
		for (int i = 0; i < rangingDims.length; i++) {
			this.rangingDims[i] = rangingDims[i];
			this.rangingOffsets[i] = rangingOffsets[i];
		}
		int fIdx = 0;
		for (int d = 0; d < tensor.rank(); d++) {
			int rIdx = findRangingIndex(rangingDims, d);
			if (rIdx >= 0) {
				index.set(d, rangingOffsets[rIdx]);
			}
			else {
				index.set(d, fixedDimValues[fIdx]);
				fIdx++;
			}
		}
	}
	
	@Override
	public long dimension(int d) {
		if (d < 0)
			throw new IllegalArgumentException("negative dimension exception");
		if (d >= rangingDims.length)
			throw new IllegalArgumentException("dimension out of bounds exception");
		return axisSize(d);
	}

	@Override
	public int numDimensions() {
		return rangingDims.length;
	}

	@Override
	public boolean alloc(long[] dims) {
		return alloc(dims, null);
	}

	@Override
	public void init(long[] dims) {
		init(dims, null);
	}

	@Override
	public void getV(IntegerIndex index, U value) {
		if (index.numDimensions() != rangingDims.length)
			throw new IllegalArgumentException("mismatched dims exception");
		for (int i = 0; i < rangingDims.length; i++) {
			long v = index.get(i);
			if (v < 0 || v >= axisSize(i))
				throw new IllegalArgumentException("out of bounds read");
			this.index.set(rangingDims[i], v + rangingOffsets[i]);
		}
		if (oob())
			throw new IllegalArgumentException("out of bounds read");
		else
			tensor.getV(this.index, value);
	}

	@Override
	public void setV(IntegerIndex index, U value) {
		if (index.numDimensions() != rangingDims.length)
			throw new IllegalArgumentException("mismatched dims exception");
		for (int i = 0; i < rangingDims.length; i++) {
			long v = index.get(i);
			if (v < 0 || v >= axisSize(i))
				throw new IllegalArgumentException("out of bounds write");
			this.index.set(rangingDims[i], v + rangingOffsets[i]);
		}
		if (oob())
			throw new IllegalArgumentException("out of bounds write");
		else
			tensor.setV(this.index, value);
	}

	@Override
	public StorageConstruction storageType() {
		return tensor.storageType();
	}

	@Override
	public int rank() { return rangingDims.length; }
	
	@Override
	public int lowerRank() {
		int count = 0;
		for (int i = 0; i < rank(); i++) {
			if (indexIsLower(i))
				count++;
		}
		return count;
	}
	
	@Override
	public int upperRank() {
		int count = 0;
		for (int i = 0; i < rank(); i++) {
			if (indexIsUpper(i))
				count++;
		}
		return count;
	}
	
	@Override
	public boolean indexIsLower(int index) {
		if (index < 0 || index >= rangingDims.length)
			throw new IllegalArgumentException("index of tensor component is outside bounds");
		return tensor.indexIsLower(rangingDims[index]);
	}
	
	@Override
	public boolean indexIsUpper(int index) {
		if (index < 0 || index >= rangingDims.length)
			throw new IllegalArgumentException("index of tensor component is outside bounds");
		return tensor.indexIsUpper(rangingDims[index]);
	}
	
	private boolean dimsCompatible(long[] newDims) {
		if (newDims.length != rangingDims.length)
			return false;
		for (int i = 0; i < rangingDims.length; i++) {
			if (newDims[i] != axisSize(i))
				return false;
		}
		return true;
	}
	
	private boolean oob() {
		for (int i = 0; i < index.numDimensions(); i++) {
			long v = index.get(i);
			if (v < 0 || v >= tensor.axisSize(i))
				return true;
		}
		return false;
	}
	
	@Override
	public boolean accessWithOneThread() {
		// TODO: we manipulate an internal index so one
		//   thread access is very important. if we make
		//   internal index a threadlocal then this could
		//   return tensor.accessWithOneThread();
		return true;
	}

	@Override
	public IndexType indexType(int index) {
		if (index < 0 || index >= rangingDims.length)
			throw new IllegalArgumentException("index of tensor component is outside bounds");
		
		int actualIndex = rangingDims[index];
		
		return tensor.indexType(actualIndex);
	}

	@Override
	public void indexTypes(IndexType[] types) {
		if (types.length != rank())
			throw new IllegalArgumentException("mismatched index types array length");

		for (int i = 0; i < types.length; i++) {
			types[i] = indexType(i);
		}
	}

	@Override
	public long axisSize(int axisNum) {
		if (axisNum < 0)
			throw new IllegalArgumentException("negative dimension exception");
		if (axisNum >= rangingDims.length)
			throw new IllegalArgumentException("dimension out of bounds exception");
		
		int actualIndex = rangingDims[axisNum];
		
		return tensor.axisSize(actualIndex) - rangingOffsets[axisNum];
	}

	@Override
	public void shape(long[] sizes) {
		if (sizes.length != rank())
			throw new IllegalArgumentException("axis count mismatch in shape() method");
		
		for (int i = 0; i < sizes.length; i++) {
			sizes[i] = axisSize(i);
		}
	}

	@Override
	public boolean alloc(long[] dims, IndexType[] indexTypes) {
		
		if (indexTypes != null && dims.length != indexTypes.length)
			throw new IllegalArgumentException("subtensor bridge alloc() given mismatched input sizes");

		if (!dimsCompatible(dims))
			throw new IllegalArgumentException("read only wrapper does not allow reallocation of data");

		if (indexTypes != null) {
			for (int i = 0; i < dims.length; i++) {
				if (indexTypes[i] != indexType(i))
					throw new IllegalArgumentException("subtensor bridge cannot change underlying index types");
			}
		}
		
		return false;
	}

	@Override
	public void init(long[] dims, IndexType[] indexTypes) {

		alloc(dims, indexTypes);

		if (dims.length == 0) {
			setV(new IntegerIndex(0), zero);
		}
		else {
			IntegerIndex idx = new IntegerIndex(dims.length);
			SamplingIterator<IntegerIndex> iter = GridIterator.compute(dims);
			while (iter.hasNext()) {
				iter.next(idx);
				setV(idx, zero);
			}
		}
	}

	@Override
	public long numElements() {
		
		long count = 1;
		
		for (int i = 0; i < rank(); i++) {
		
			count *= axisSize(i);
		}

		return count;
	}
}
