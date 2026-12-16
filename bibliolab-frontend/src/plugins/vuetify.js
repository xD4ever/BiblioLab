/**
 * plugins/vuetify.ts
 *
 * Framework documentation: https://vuetifyjs.com`
 */

// Composables
import { createVuetify } from 'vuetify'
// Styles
import '@mdi/font/css/materialdesignicons.css'
import 'vuetify/styles'

// https://vuetifyjs.com/en/introduction/why-vuetify/#feature-guides
export default createVuetify({
  // Thème clair aux couleurs du wireframe (docs/wireframe.png).
  theme: {
    defaultTheme: 'bibliolab',
    themes: {
      bibliolab: {
        dark: false,
        colors: {
          'primary': '#2563EB',
          'success': '#16A34A',
          'error': '#DC2626',
          'warning': '#D97706',
          'info': '#2563EB',
          'background': '#FFFFFF',
          'surface': '#FFFFFF',
          'surface-light': '#F1F5F9',
        },
      },
    },
  },
})
