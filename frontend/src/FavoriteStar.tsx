import { IconButton } from '@mui/material'
import StarIcon from '@mui/icons-material/Star'
import StarBorderIcon from '@mui/icons-material/StarBorder'

// Filled and disabled for the favorite (there is no un-mark), outline and clickable otherwise.
export default function FavoriteStar({
  favorite,
  disabled,
  onMark,
}: {
  favorite: boolean
  disabled: boolean
  onMark: () => void
}) {
  return (
    <IconButton
      aria-label={favorite ? 'Favorite list' : 'Mark as favorite'}
      color="warning"
      disabled={favorite || disabled}
      onClick={onMark}
      sx={favorite ? { '&.Mui-disabled': { color: 'warning.main' } } : undefined}
    >
      {favorite ? <StarIcon /> : <StarBorderIcon />}
    </IconButton>
  )
}
