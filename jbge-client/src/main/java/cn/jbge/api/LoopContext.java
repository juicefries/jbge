/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2026 juicefries
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 */

package cn.jbge.api;

import io.github.juicefries.fct.sign.ApiSign;
import io.github.juicefries.fct.sign.Copyable;

@ApiSign.ReadOnly(since = "0.0.1")
public abstract class LoopContext implements Copyable {

    protected float speed = 1.0f;
    protected boolean pause = false;

    protected LoopContext() {

    }

    public boolean isPause() {
        return pause;
    }

    public float getSpeed() {
        return speed;
    }

    @Override
    @ApiSign.ReadOnly(since = "0.0.1",throwOnWrite = false)
    public LoopContext copy() {
        LoopContext lc = new LoopContext() {};
        lc.pause = pause;
        lc.speed = speed;
        return lc;
    }

}
