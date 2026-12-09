<script>
export default {
  name: 'DataState',
  props: {
    state: {
      type: String,
      required: true,
      validator: value => ['loading', 'empty', 'error', 'partial'].includes(value)
    },
    title: {
      type: String,
      required: true
    },
    message: {
      type: String,
      default: ''
    }
  },
  computed: {
    icon() {
      const icons = {
        empty: 'bi-inbox',
        error: 'bi-exclamation-circle',
        partial: 'bi-exclamation-triangle'
      };

      return icons[this.state];
    }
  }
};
</script>

<template>
  <div
      class="text-center m-4 p-5"
      :class="{
        'data-state-empty': state === 'empty',
        'data-state-error': state === 'error',
        'data-state-warning': state === 'partial'
      }"
      :role="state === 'error' ? 'alert' : 'status'"
      :aria-busy="state === 'loading'"
  >
    <span v-if="state === 'loading'" class="spinner-border" aria-hidden="true"></span>
    <i v-else :class="['bi', icon, 'data-state-icon']" aria-hidden="true"></i>
    <h5 class="mt-2 mb-1">{{ title }}</h5>
    <p v-if="message" class="mb-0">{{ message }}</p>
    <slot/>
  </div>
</template>

<style scoped>
.data-state-empty {
  color: #495057;
}

.data-state-error {
  color: #842029;
}

.data-state-warning {
  color: #664d03;
}

.data-state-icon {
  font-size: 1.5rem;
}
</style>
