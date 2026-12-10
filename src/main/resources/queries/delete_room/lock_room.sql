select id -- not null
from rooms
where id = :id
for update
