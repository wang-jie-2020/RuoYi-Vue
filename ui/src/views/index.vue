<template>
  <div class="app-container home">
    <h2>{{ name }}</h2>
    <p style="color: #8492a6;">基于 RuoYi-Vue 二次开发的基础骨架（MyBatis-Plus / 雪花ID / EasyExcel）</p>
  </div>
</template>

<script>
export default {
  name: "Index",
  computed: {
    name() {
      return this.$store.getters.name
    }
  }
}
</script>

<style scoped lang="scss">
.home { padding: 30px; }
</style>
