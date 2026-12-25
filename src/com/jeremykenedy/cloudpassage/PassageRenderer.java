package com.jeremykenedy.cloudpassage;

import static android.opengl.GLES20.*;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import java.io.*;
import java.nio.*;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class PassageRenderer implements GLSurfaceView.Renderer {
  private final Context context;
  private final PassageOptions options;
  volatile float seconds;
  private int program,
      timeLocation,
      resolve,
      buffer,
      frame,
      width,
      height,
      renderWidth,
      renderHeight;
  private FloatBuffer vertices;

  PassageRenderer(Context context, PassageOptions options) {
    this.context = context;
    this.options = options;
  }

  private int shader(int type, String file) {
    try (InputStream stream = context.getAssets().open(file)) {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      byte[] chunk = new byte[4096];
      for (int n; (n = stream.read(chunk)) != -1; ) bytes.write(chunk, 0, n);
      int shader = glCreateShader(type);
      glShaderSource(shader, bytes.toString("UTF-8"));
      glCompileShader(shader);
      int[] status = new int[1];
      glGetShaderiv(shader, GL_COMPILE_STATUS, status, 0);
      if (status[0] == 0) throw new IllegalStateException(file + " " + glGetShaderInfoLog(shader));
      return shader;
    } catch (IOException e) {
      throw new IllegalStateException(file, e);
    }
  }

  private int link(String fragment) {
    int p = glCreateProgram();
    int vs = shader(GL_VERTEX_SHADER, "scene.vert"), fs = shader(GL_FRAGMENT_SHADER, fragment);
    glAttachShader(p, vs);
    glAttachShader(p, fs);
    glBindAttribLocation(p, 0, "grid");
    glLinkProgram(p);
    glDeleteShader(vs);
    glDeleteShader(fs);
    int[] status = new int[1];
    glGetProgramiv(p, GL_LINK_STATUS, status, 0);
    if (status[0] == 0) throw new IllegalStateException(glGetProgramInfoLog(p));
    glUseProgram(p);
    glUniform1f(glGetUniformLocation(p, "brightness"), options.brightness);
    glUniform1f(glGetUniformLocation(p, "density"), options.density);
    glUniform1f(glGetUniformLocation(p, "palette"), options.palette);
    return p;
  }

  @Override
  public void onSurfaceCreated(GL10 gl, EGLConfig config) {
    resolve = link("resolve.frag");
    glUniform1i(glGetUniformLocation(resolve, "frame"), 2);
    int[] names = new int[1];
    glGenFramebuffers(1, names, 0);
    buffer = names[0];
    glGenTextures(1, names, 0);
    frame = names[0];
    program = link("scene.frag");
    glEnableVertexAttribArray(0);
    glClearColor(.003f, .005f, .014f, 1);
    vertices = ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer();
    vertices.put(new float[] {0, 0, 1, 0, 0, 1, 1, 1}).position(0);
    bind("volume", "volume.png", 0);
    bind("cloudMap", "turbulence.jpg", 1);
    timeLocation = glGetUniformLocation(program, "t");
  }

  private void bind(String name, String file, int unit) {
    try (InputStream input = context.getAssets().open(file)) {
      Bitmap map = BitmapFactory.decodeStream(input);
      int[] id = new int[1];
      glGenTextures(1, id, 0);
      glActiveTexture(GL_TEXTURE0 + unit);
      glBindTexture(GL_TEXTURE_2D, id[0]);
      GLUtils.texImage2D(GL_TEXTURE_2D, 0, map, 0);
      map.recycle();
      glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
      glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
      glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
      glUniform1i(glGetUniformLocation(program, name), unit);
    } catch (IOException e) {
      throw new IllegalStateException(file, e);
    }
  }

  @Override
  public void onSurfaceChanged(GL10 gl, int w, int h) {
    width = w;
    height = h;
    float scale = Math.min(1f, 736f / Math.max(w, h));
    renderWidth = Math.max(1, Math.round(w * scale));
    renderHeight = Math.max(1, Math.round(h * scale));
    glActiveTexture(GL_TEXTURE2);
    glBindTexture(GL_TEXTURE_2D, frame);
    glTexImage2D(
        GL_TEXTURE_2D, 0, GL_RGBA, renderWidth, renderHeight, 0, GL_RGBA, GL_UNSIGNED_BYTE, null);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
    glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    glBindFramebuffer(GL_FRAMEBUFFER, buffer);
    glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, frame, 0);
    if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE)
      throw new IllegalStateException("Could not create cloud buffer");
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    glUseProgram(program);
    glUniform2f(glGetUniformLocation(program, "resolution"), renderWidth, renderHeight);
    glUseProgram(resolve);
    glUniform2f(glGetUniformLocation(resolve, "pixel"), 1f / renderWidth, 1f / renderHeight);
  }

  @Override
  public void onDrawFrame(GL10 gl) {
    glBindFramebuffer(GL_FRAMEBUFFER, buffer);
    glViewport(0, 0, renderWidth, renderHeight);
    glUseProgram(program);
    glUniform1f(timeLocation, seconds * options.speed);
    glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, vertices);
    glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
    glBindFramebuffer(GL_FRAMEBUFFER, 0);
    glViewport(0, 0, width, height);
    glUseProgram(resolve);
    glDrawArrays(GL_TRIANGLE_STRIP, 0, 4);
  }
}
