# Occupant Eviction Feature - Implementation Summary

## Overview
Implemented a comprehensive occupant eviction system that allows wardens to evict students from beds when changing room status from FULL to AVAILABLE or PARTIALLY_OCCUPIED.

## Backend Implementation

### 1. New DTOs

**OccupantResponseDTO** (`dto/response/OccupantResponseDTO.java`)
- Contains occupant information displayed in the eviction modal
- Fields: studentId, bedId, bedLabel, studentName, username, email

**EvictOccupantRequestDTO** (`dto/request/EvictOccupantRequestDTO.java`)
- Request body for eviction endpoint
- Fields: bedId, reason (for logging), newRoomStatus

### 2. RoomService Interface (`service/RoomService.java`)
Added two new methods:
```java
List<OccupantResponseDTO> getOccupants(Long roomId);
RoomResponseDTO evictOccupant(Long roomId, EvictOccupantRequestDTO request);
```

### 3. RoomServiceImpl (`service/impl/RoomServiceImpl.java`)

**getOccupants()** - Retrieves all occupied beds in a room
- Filters beds with status = OCCUPIED and non-null occupant
- Maps to OccupantResponseDTO with student details

**evictOccupant()** - Handles the eviction process
- Validates bed exists and belongs to room
- Validates bed is currently occupied
- Detaches student from bed (sets occupant to null)
- Sets bed status to AVAILABLE
- Updates student's allocatedBed to null
- Updates room status to the requested status
- Logs the eviction with reason

### 4. WardenController (`controller/WardenController.java`)
Added two new endpoints:

**GET /api/warden/rooms/{id}/occupants**
- Returns list of current occupants in a room
- Used by frontend to populate occupant selection dropdown

**POST /api/warden/rooms/{id}/evict-occupant**
- Accepts EvictOccupantRequestDTO
- Calls roomService.evictOccupant()
- Returns updated RoomResponseDTO with new status

## Frontend Implementation

### 1. API Client (`src/api/client.ts`)
Added to `wardenAPI`:
```typescript
getOccupants: (roomId: number) => api.get(`/warden/rooms/${roomId}/occupants`),
evictOccupant: (roomId: number, data: any) => api.post(`/warden/rooms/${roomId}/evict-occupant`, data),
```

### 2. WardenDashboard State Management (`src/pages/WardenDashboard.tsx`)
New state variables:
- `showEvictionModal`: Toggle modal visibility
- `selectedRoomForEviction`: Current room being processed
- `occupantsToEvict`: List of occupants in the room
- `selectedOccupantId`: Selected occupant to evict (bed ID)
- `evictionReason`: Reason text for audit logging
- `newRoomStatusAfterEviction`: Target room status

### 3. Workflow Logic

**handleRoomStatusUpdate()**
- When warden clicks "Update" button in Rooms tab
- Checks if current room status is FULL and new status is AVAILABLE or PARTIALLY_OCCUPIED
- If yes: Fetches occupants and shows eviction modal
- If no: Updates room status normally (no eviction needed)

**handleEvictOccupant()**
- Called when warden confirms eviction in modal
- Validates occupant selection
- Calls evictOccupant API endpoint
- Updates room in state with new status
- Resets all modal state variables
- Shows success message

### 4. Eviction Modal UI
- Located at bottom of WardenDashboard component
- Shows room identifier (Block-RoomNumber)
- Shows current status (FULL) and target status
- Dropdown to select occupant (displays student name + bed label)
- Textarea for eviction reason (pre-filled with "Room status change")
- Cancel and Evict & Update Status buttons
- Disabled state during API call

## Workflow

1. **Warden views Rooms tab** - Lists all rooms with current status
2. **Warden selects "FULL" room** - Chooses new status (AVAILABLE or PARTIALLY_OCCUPIED)
3. **System detects conflict** - Room is FULL, can't change to lower occupancy status
4. **Modal shows occupants** - Fetches all students currently in that room
5. **Warden selects occupant** - Chooses which student to evict
6. **Warden adds reason** - Enters or keeps default reason
7. **Eviction executes** - 
   - Student detached from bed
   - Bed status set to AVAILABLE
   - Room status updated
   - Eviction logged
8. **UI updates** - Room now shows new status and updated bed availability

## Features

✅ Automatic conflict detection (FULL → AVAILABLE/PARTIALLY_OCCUPIED)
✅ No modal shown for valid transitions (FULL → UNDER_MAINTENANCE, etc.)
✅ Occupant selection with student name and bed label
✅ Reason tracking for audit purposes
✅ Prevents eviction without selecting an occupant
✅ API validation of bed ownership and occupancy status
✅ Transaction-safe database updates
✅ Error handling and user feedback

## Edge Cases Handled

1. **No occupants in room** - Frontend won't show modal if room has no beds
2. **Invalid bed selection** - Backend validates bed exists and belongs to room
3. **Double eviction attempt** - Backend checks occupancy status before evicting
4. **Concurrent evictions** - Optimistic locking via @Version on Room and Bed
5. **Missing student data** - Nullable checks in occupant mapping

## Future Enhancements

- Notify evicted student via email/notification
- Log eviction history per student
- Auto-reallocation to alternative room
- Manager approval workflow for evictions
- Bulk eviction (evict all occupants from room)
