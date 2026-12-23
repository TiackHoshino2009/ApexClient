package dev.ApexClient.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import dev.ApexClient.KryptonClient;
import dev.ApexClient.asset.AssetLoader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gl.UniformType;
import net.minecraft.util.Identifier;

public abstract class RenderPipelines {
   private static final List<RenderPipeline> PIPELINES = new ArrayList<>();
   public static final RenderPipeline POST_OUTLINE = register(
      new PipelineBuilder(new Snippet[0])
         .location(KryptonClient.id("pipeline/post/outline"))
         .vertexFormat(VertexFormats.POS2, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/post-process/base.vert"))
         .fragmentShader(KryptonClient.id("shaders/post-process/outline.frag"))
         .sampler("u_Texture")
         .uniform("PostData", UniformType.UNIFORM_BUFFER)
         .uniform("OutlineData", UniformType.UNIFORM_BUFFER)
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   private static final Snippet MESH_UNIFORMS = RenderPipeline.builder().withUniform("MeshData", UniformType.UNIFORM_BUFFER).buildSnippet();
   public static final RenderPipeline WORLD_COLORED = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/world_colored"))
         .vertexFormat(net.minecraft.client.render.VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/pos_color.vert"))
         .fragmentShader(KryptonClient.id("shaders/pos_color.frag"))
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline WORLD_COLORED_LINES = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .lineSmooth()
         .location(KryptonClient.id("pipeline/world_colored_lines"))
         .vertexFormat(net.minecraft.client.render.VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
         .vertexShader(KryptonClient.id("shaders/pos_color.vert"))
         .fragmentShader(KryptonClient.id("shaders/pos_color.frag"))
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline WORLD_COLORED_DEPTH = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/world_colored_depth"))
         .vertexFormat(net.minecraft.client.render.VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/pos_color.vert"))
         .fragmentShader(KryptonClient.id("shaders/pos_color.frag"))
         .depthTest(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline WORLD_COLORED_LINES_DEPTH = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .lineSmooth()
         .location(KryptonClient.id("pipeline/world_colored_lines_depth"))
         .vertexFormat(net.minecraft.client.render.VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
         .vertexShader(KryptonClient.id("shaders/pos_color.vert"))
         .fragmentShader(KryptonClient.id("shaders/pos_color.frag"))
         .depthTest(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline UI_COLORED = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/ui_colored"))
         .vertexFormat(VertexFormats.POS2_COLOR, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/pos_color.vert"))
         .fragmentShader(KryptonClient.id("shaders/pos_color.frag"))
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(true)
         .build()
   );
   public static final RenderPipeline UI_COLORED_LINES = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/ui_colored_lines"))
         .vertexFormat(VertexFormats.POS2_COLOR, DrawMode.DEBUG_LINES)
         .vertexShader(KryptonClient.id("shaders/pos_color.vert"))
         .fragmentShader(KryptonClient.id("shaders/pos_color.frag"))
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(true)
         .build()
   );
   public static final RenderPipeline UI_TEXTURED = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/ui_textured"))
         .vertexFormat(VertexFormats.POS2_TEXTURE_COLOR, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/pos_tex_color.vert"))
         .fragmentShader(KryptonClient.id("shaders/pos_tex_color.frag"))
         .sampler("u_Texture")
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(true)
         .build()
   );
   public static final RenderPipeline UI_SDF_ICON = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/ui_sdf_icon"))
         .vertexFormat(VertexFormats.POS2_TEXTURE_COLOR, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/sdf_icon.vert"))
         .fragmentShader(KryptonClient.id("shaders/sdf_icon.frag"))
         .sampler("u_Texture")
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(true)
         .build()
   );
   public static final RenderPipeline WORLD_TEXTURED = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/world_textured"))
         .vertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/pos_tex_color.vert"))
         .fragmentShader(KryptonClient.id("shaders/pos_tex_color.frag"))
         .sampler("u_Texture")
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline UI_TEXT = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/ui_text"))
         .vertexFormat(VertexFormats.POS2_TEXTURE_COLOR, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/text.vert"))
         .fragmentShader(KryptonClient.id("shaders/text.frag"))
         .sampler("u_Texture")
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(true)
         .build()
   );
   public static final RenderPipeline POST_IMAGE = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/post/image"))
         .vertexFormat(VertexFormats.POS2, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/post-process/base.vert"))
         .fragmentShader(KryptonClient.id("shaders/post-process/image.frag"))
         .sampler("u_Texture")
         .sampler("u_TextureI")
         .uniform("PostData", UniformType.UNIFORM_BUFFER)
         .uniform("ImageData", UniformType.UNIFORM_BUFFER)
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline BLUR_DOWN = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/blur/down"))
         .vertexFormat(VertexFormats.POS2, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/blur.vert"))
         .fragmentShader(KryptonClient.id("shaders/blur_down.frag"))
         .sampler("u_Texture")
         .uniform("BlurData", UniformType.UNIFORM_BUFFER)
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline BLUR_UP = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/blur/up"))
         .vertexFormat(VertexFormats.POS2, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/blur.vert"))
         .fragmentShader(KryptonClient.id("shaders/blur_up.frag"))
         .sampler("u_Texture")
         .uniform("BlurData", UniformType.UNIFORM_BUFFER)
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline ROUNDED_GLASS = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/rounded_glass"))
         .vertexFormat(VertexFormats.POS2, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/rounded_glass.vert"))
         .fragmentShader(KryptonClient.id("shaders/rounded_glass.frag"))
         .sampler("u_BlurTex")
         .uniform("GlassData", UniformType.UNIFORM_BUFFER)
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline BLUR_SAMPLE = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/blur_sample"))
         .vertexFormat(VertexFormats.POS2, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/blur_sample.vert"))
         .fragmentShader(KryptonClient.id("shaders/blur_sample.frag"))
         .sampler("u_BlurTex")
         .uniform("BlurSampleData", UniformType.UNIFORM_BUFFER)
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline BLUR_PASSTHROUGH = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/blur/passthrough"))
         .vertexFormat(VertexFormats.POS2, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/passthrough.vert"))
         .fragmentShader(KryptonClient.id("shaders/passthrough.frag"))
         .sampler("u_Texture")
         .uniform("BlurData", UniformType.UNIFORM_BUFFER)
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline ROUNDED_SOLID = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/rounded_solid"))
         .vertexFormat(VertexFormats.POS2, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/rounded_glass.vert"))
         .fragmentShader(KryptonClient.id("shaders/rounded_solid.frag"))
         .uniform("GlassData", UniformType.UNIFORM_BUFFER)
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline ROUNDED_SOLID_BATCH = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/rounded_solid_batch"))
         .vertexFormat(VertexFormats.ROUNDED_RECT, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/rounded_solid_batch.vert"))
         .fragmentShader(KryptonClient.id("shaders/rounded_solid_batch.frag"))
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );
   public static final RenderPipeline ROUNDED_GLASS_BATCH = register(
      new PipelineBuilder(new Snippet[]{MESH_UNIFORMS})
         .location(KryptonClient.id("pipeline/rounded_glass_batch"))
         .vertexFormat(VertexFormats.ROUNDED_RECT, DrawMode.TRIANGLES)
         .vertexShader(KryptonClient.id("shaders/rounded_solid_batch.vert"))
         .fragmentShader(KryptonClient.id("shaders/rounded_glass_batch.frag"))
         .sampler("u_BlurTex")
         .uniform("GlassBatchData", UniformType.UNIFORM_BUFFER)
         .depthTest(DepthTestFunction.NO_DEPTH_TEST)
         .depthWrite(false)
         .blend(BlendFunction.TRANSLUCENT)
         .cull(false)
         .build()
   );

   private RenderPipelines() {
   }

   private static RenderPipeline register(RenderPipeline pipeline) {
      PIPELINES.add(pipeline);
      return pipeline;
   }

   public static void precompile() {
      GpuDevice device = RenderSystem.getDevice();

      for (RenderPipeline pipeline : PIPELINES) {
         device.precompilePipeline(pipeline, (id, type) -> loadShader(id, type));
      }
   }

   private static String loadShader(Identifier id, ShaderType type) {
      byte[] source = AssetLoader.load("s", id.getPath());
      if (source == null) {
         throw new RuntimeException("Shader missing or tampered: " + id);
      } else {
         return new String(source, StandardCharsets.UTF_8);
      }
   }
}
